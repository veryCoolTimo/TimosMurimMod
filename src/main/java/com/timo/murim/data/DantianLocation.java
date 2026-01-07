package com.timo.murim.data;

/**
 * Dantian location - affects cultivation bonuses and risks
 */
public enum DantianLocation {
    NONE(0, "None"),
    LOWER(1, "Lower Dantian"),    // Below navel - +20% qi_max, +10 stability, +5 qi cost for advanced
    MIDDLE(2, "Middle Dantian"),  // Heart/chest - -20% steps cooldown, -0.05s endlag, +30% stability decay
    UPPER(3, "Upper Dantian");    // Head - +30% insight gain, +10% crit, crack at stability < 25

    private final int index;
    private final String displayName;

    DantianLocation(int index, String displayName) {
        this.index = index;
        this.displayName = displayName;
    }

    public int getIndex() {
        return index;
    }

    public String getDisplayName() {
        return displayName;
    }

    // Bonus multipliers

    /**
     * Qi max multiplier (Lower: 1.2, others: 1.0)
     */
    public float getQiMaxMultiplier() {
        return this == LOWER ? 1.2f : 1.0f;
    }

    /**
     * Base stability bonus (Lower: +10, others: 0)
     */
    public int getStabilityBonus() {
        return this == LOWER ? 10 : 0;
    }

    /**
     * Extra qi cost for advanced techniques (Lower: +5, others: 0)
     */
    public int getAdvancedTechniqueCostBonus() {
        return this == LOWER ? 5 : 0;
    }

    /**
     * Steps cooldown multiplier (Middle: 0.8, others: 1.0)
     */
    public float getStepsCooldownMultiplier() {
        return this == MIDDLE ? 0.8f : 1.0f;
    }

    /**
     * Endlag reduction in seconds (Middle: 0.05, others: 0)
     */
    public float getEndlagReduction() {
        return this == MIDDLE ? 0.05f : 0.0f;
    }

    /**
     * Stability decay multiplier (Middle: 1.3, others: 1.0)
     */
    public float getStabilityDecayMultiplier() {
        return this == MIDDLE ? 1.3f : 1.0f;
    }

    /**
     * Insight gain multiplier (Upper: 1.3, others: 1.0)
     */
    public float getInsightGainMultiplier() {
        return this == UPPER ? 1.3f : 1.0f;
    }

    /**
     * Crit chance bonus (Upper: 0.1, others: 0)
     */
    public float getCritBonus() {
        return this == UPPER ? 0.1f : 0.0f;
    }

    /**
     * Stability threshold for crack risk (Upper: 25, others: 20)
     */
    public int getCrackThreshold() {
        return this == UPPER ? 25 : 20;
    }

    public static DantianLocation fromIndex(int index) {
        for (DantianLocation loc : values()) {
            if (loc.index == index) {
                return loc;
            }
        }
        return NONE;
    }
}
