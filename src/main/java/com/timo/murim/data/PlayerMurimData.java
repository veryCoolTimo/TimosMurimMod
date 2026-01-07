package com.timo.murim.data;

import net.minecraft.nbt.NbtCompound;

/**
 * Core player cultivation data
 * Stores all murim-related stats: Qi, Stability, Body, Insight, Realm, Dantian
 */
public class PlayerMurimData {

    // === Constants (from MVP doc) ===
    public static final float BASE_QI_REGEN = 1.0f;          // per second
    public static final float MEDITATION_QI_BONUS = 5.0f;    // per second while meditating
    public static final int BASE_STABILITY = 50;
    public static final int ADVANCED_CAST_STABILITY_COST = 15;
    public static final int SIMPLE_CAST_STABILITY_COST = 3;
    public static final float MEDITATION_STABILITY_REGEN = 2.0f;  // per second
    public static final int PILL_STABILITY_RESTORE = 30;

    public static final int HIT_MASTERY_XP = 10;
    public static final int DUMMY_MASTERY_XP = 3;

    public static final int BODY_XP_PER_DAMAGE = 2;
    public static final int BODY_XP_PER_TRAINING = 5;
    public static final int INSIGHT_XP_PER_TECHNIQUE = 3;
    public static final int INSIGHT_XP_PER_MANUAL = 50;

    // === Player Data Fields ===
    private Realm realm = Realm.MORTAL;
    private DantianLocation dantianLocation = DantianLocation.NONE;
    private DantianState dantianState = DantianState.HEALTHY;
    private int seedLevel = 0;  // 1-10 after dantian formed

    private float qiCurrent = 0;
    private int stability = BASE_STABILITY;

    private int bodyXp = 0;
    private int bodyLevel = 0;

    private int insightXp = 0;
    private int insightLevel = 0;

    // Cooldowns and timers
    private long lastCombatTime = 0;  // for combat lock
    private int consecutiveAdvancedCasts = 0;  // for broken dantian risk

    // === Qi System ===

    /**
     * Calculate maximum Qi based on realm, seed level, dantian location/state
     */
    public int getQiMax() {
        if (realm == Realm.MORTAL) return 0;

        // Base from realm + seed level bonus
        int base = realm.getBaseQiMax();
        int seedBonus = seedLevel * getQiPerSeedLevel();

        float total = base + seedBonus;

        // Apply dantian location multiplier (Lower: +20%)
        total *= dantianLocation.getQiMaxMultiplier();

        // Apply dantian state multiplier (Cracked: -20%, Broken: 0)
        total *= dantianState.getQiMaxMultiplier();

        return Math.round(total);
    }

    /**
     * Qi bonus per seed level based on realm
     */
    private int getQiPerSeedLevel() {
        return switch (realm) {
            case MORTAL -> 0;
            case DANTIAN_SEED -> 10;
            case QI_CIRCULATION -> 15;
            case SWORD_QI -> 20;
        };
    }

    /**
     * Calculate Qi regeneration per second
     */
    public float getQiRegen(boolean meditating) {
        if (realm == Realm.MORTAL) return 0;

        float regen = BASE_QI_REGEN;

        // Meditation bonus
        if (meditating) {
            regen += MEDITATION_QI_BONUS;
        }

        // Realm bonus
        regen *= realm.getQiRegenMultiplier();

        // Dantian state multiplier (Cracked: -30%, Broken: 0)
        regen *= dantianState.getQiRegenMultiplier();

        return regen;
    }

    /**
     * Consume Qi for technique use
     * @return true if successful, false if not enough Qi
     */
    public boolean consumeQi(int amount) {
        if (qiCurrent >= amount) {
            qiCurrent -= amount;
            return true;
        }
        return false;
    }

    /**
     * Regenerate Qi (call every tick with delta time)
     */
    public void regenQi(float deltaSeconds, boolean meditating) {
        float regen = getQiRegen(meditating) * deltaSeconds;
        qiCurrent = Math.min(qiCurrent + regen, getQiMax());
    }

    // === Stability System ===

    /**
     * Get maximum stability (affected by body level and dantian)
     */
    public int getMaxStability() {
        return BASE_STABILITY + (bodyLevel * 2) + dantianLocation.getStabilityBonus();
    }

    /**
     * Consume stability when using techniques
     */
    public void consumeStability(int amount, boolean isAdvanced) {
        float multiplier = dantianLocation.getStabilityDecayMultiplier();
        int cost = isAdvanced ? ADVANCED_CAST_STABILITY_COST : SIMPLE_CAST_STABILITY_COST;
        cost = Math.round(cost * multiplier);
        stability = Math.max(0, stability - cost);

        // Track consecutive advanced casts for broken dantian risk
        if (isAdvanced) {
            consecutiveAdvancedCasts++;
            checkDantianBreakRisk();
        } else {
            consecutiveAdvancedCasts = 0;
        }
    }

    /**
     * Regenerate stability (meditating)
     */
    public void regenStability(float deltaSeconds) {
        float regen = MEDITATION_STABILITY_REGEN * deltaSeconds;
        stability = Math.min(Math.round(stability + regen), getMaxStability());
    }

    /**
     * Check if using advanced technique risks cracking dantian
     */
    public boolean riskscrack() {
        return stability < dantianLocation.getCrackThreshold();
    }

    /**
     * Check and apply dantian break from overuse
     */
    private void checkDantianBreakRisk() {
        // 2 advanced casts in a row with stability < 10 = broken
        if (consecutiveAdvancedCasts >= 2 && stability < 10 && dantianState == DantianState.HEALTHY) {
            dantianState = DantianState.BROKEN;
        }
        // Single advanced cast with low stability = cracked
        else if (riskscrack() && dantianState == DantianState.HEALTHY) {
            dantianState = DantianState.CRACKED;
        }
    }

    // === Body System ===

    /**
     * Add body XP (from damage taken or training)
     */
    public void addBodyXp(int xp) {
        bodyXp += xp;
        updateBodyLevel();
    }

    private void updateBodyLevel() {
        // Simple leveling: 100 XP per level
        int newLevel = bodyXp / 100;
        if (newLevel > bodyLevel) {
            bodyLevel = newLevel;
        }
    }

    // === Insight System ===

    /**
     * Add insight XP (from technique use or manuals)
     */
    public void addInsightXp(int xp) {
        // Apply dantian location multiplier
        float multiplier = dantianLocation.getInsightGainMultiplier();
        insightXp += Math.round(xp * multiplier);
        updateInsightLevel();
    }

    private void updateInsightLevel() {
        // Simple leveling: 100 XP per level
        int newLevel = insightXp / 100;
        if (newLevel > insightLevel) {
            insightLevel = newLevel;
        }
    }

    /**
     * Get mastery XP multiplier from insight
     */
    public float getMasteryXpMultiplier() {
        return 1.0f + (insightLevel * 0.1f);
    }

    // === Seed Level (Dantian Growth) ===

    /**
     * XP needed for next seed level
     */
    public int getSeedXpToNextLevel() {
        if (seedLevel >= 10) return 0;
        return (int) (50 * Math.pow(1.3, seedLevel));
    }

    // === Realm Breakthrough ===

    /**
     * Check if player meets requirements for next realm
     */
    public boolean canBreakthrough() {
        return switch (realm) {
            case MORTAL -> false;  // Need ritual first
            case DANTIAN_SEED -> bodyLevel >= 5 && insightLevel >= 5;
            case QI_CIRCULATION -> bodyLevel >= 15 && insightLevel >= 15;
            case SWORD_QI -> false;  // Max realm in MVP
        };
    }

    /**
     * Attempt realm breakthrough
     */
    public boolean breakthrough() {
        if (!canBreakthrough()) return false;

        realm = switch (realm) {
            case DANTIAN_SEED -> Realm.QI_CIRCULATION;
            case QI_CIRCULATION -> Realm.SWORD_QI;
            default -> realm;
        };
        return true;
    }

    // === Combat Lock ===

    public void markCombat() {
        lastCombatTime = System.currentTimeMillis();
    }

    public boolean isInCombat() {
        return System.currentTimeMillis() - lastCombatTime < 10000;  // 10 seconds
    }

    // === Dantian Formation ===

    /**
     * Form dantian after successful ritual
     */
    public void formDantian(DantianLocation location, boolean cracked) {
        if (realm != Realm.MORTAL) return;

        this.dantianLocation = location;
        this.realm = Realm.DANTIAN_SEED;
        this.seedLevel = 1;
        this.dantianState = cracked ? DantianState.CRACKED : DantianState.HEALTHY;
        this.qiCurrent = getQiMax();  // Start with full Qi
    }

    // === Healing ===

    /**
     * Heal cracked dantian (with pill + meditation)
     */
    public boolean healCrack() {
        if (dantianState != DantianState.CRACKED) return false;
        dantianState = DantianState.HEALTHY;
        return true;
    }

    /**
     * Restore broken dantian (rare pill + ritual)
     */
    public boolean restoreBroken() {
        if (dantianState != DantianState.BROKEN) return false;
        dantianState = DantianState.HEALTHY;
        qiCurrent = getQiMax() * 0.5f;  // Restore with 50% Qi
        return true;
    }

    // === NBT Serialization ===

    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putInt("realm", realm.getIndex());
        nbt.putInt("dantianLocation", dantianLocation.getIndex());
        nbt.putInt("dantianState", dantianState.getIndex());
        nbt.putInt("seedLevel", seedLevel);

        nbt.putFloat("qiCurrent", qiCurrent);
        nbt.putInt("stability", stability);

        nbt.putInt("bodyXp", bodyXp);
        nbt.putInt("bodyLevel", bodyLevel);

        nbt.putInt("insightXp", insightXp);
        nbt.putInt("insightLevel", insightLevel);

        nbt.putLong("lastCombatTime", lastCombatTime);
        nbt.putInt("consecutiveAdvancedCasts", consecutiveAdvancedCasts);

        return nbt;
    }

    public void readNbt(NbtCompound nbt) {
        realm = Realm.fromIndex(nbt.getInt("realm"));
        dantianLocation = DantianLocation.fromIndex(nbt.getInt("dantianLocation"));
        dantianState = DantianState.fromIndex(nbt.getInt("dantianState"));
        seedLevel = nbt.getInt("seedLevel");

        qiCurrent = nbt.getFloat("qiCurrent");
        stability = nbt.getInt("stability");

        bodyXp = nbt.getInt("bodyXp");
        bodyLevel = nbt.getInt("bodyLevel");

        insightXp = nbt.getInt("insightXp");
        insightLevel = nbt.getInt("insightLevel");

        lastCombatTime = nbt.getLong("lastCombatTime");
        consecutiveAdvancedCasts = nbt.getInt("consecutiveAdvancedCasts");
    }

    // === Getters ===

    public Realm getRealm() { return realm; }
    public DantianLocation getDantianLocation() { return dantianLocation; }
    public DantianState getDantianState() { return dantianState; }
    public int getSeedLevel() { return seedLevel; }
    public float getQiCurrent() { return qiCurrent; }
    public int getStability() { return stability; }
    public int getBodyXp() { return bodyXp; }
    public int getBodyLevel() { return bodyLevel; }
    public int getInsightXp() { return insightXp; }
    public int getInsightLevel() { return insightLevel; }

    // === Setters (for testing/debug) ===

    public void setQiCurrent(float qi) { this.qiCurrent = Math.min(qi, getQiMax()); }
    public void setStability(int stability) { this.stability = Math.min(stability, getMaxStability()); }
    public void setRealm(Realm realm) { this.realm = realm; }
    public void setSeedLevel(int level) { this.seedLevel = Math.max(0, Math.min(10, level)); }
    public void setDantianState(DantianState state) { this.dantianState = state; }
}
