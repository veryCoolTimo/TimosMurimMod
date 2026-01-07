package com.timo.murim.data;

/**
 * Cultivation realms - stages of martial arts progression
 */
public enum Realm {
    MORTAL(0, "Mortal", 0, 0, 0),
    DANTIAN_SEED(1, "Dantian Seed", 50, 1.0f, 0),
    QI_CIRCULATION(2, "Qi Circulation", 100, 1.5f, 1),
    SWORD_QI(3, "Sword Qi", 150, 2.0f, 1);

    private final int index;
    private final String displayName;
    private final int baseQiMax;
    private final float qiRegenMultiplier;
    private final int bonusTechniqueSlots;

    Realm(int index, String displayName, int baseQiMax, float qiRegenMultiplier, int bonusTechniqueSlots) {
        this.index = index;
        this.displayName = displayName;
        this.baseQiMax = baseQiMax;
        this.qiRegenMultiplier = qiRegenMultiplier;
        this.bonusTechniqueSlots = bonusTechniqueSlots;
    }

    public int getIndex() {
        return index;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getBaseQiMax() {
        return baseQiMax;
    }

    public float getQiRegenMultiplier() {
        return qiRegenMultiplier;
    }

    public int getBonusTechniqueSlots() {
        return bonusTechniqueSlots;
    }

    /**
     * Check if this realm allows using advanced techniques
     */
    public boolean canUseAdvancedTechniques() {
        return this == SWORD_QI;
    }

    /**
     * Check if this realm has a dantian (not mortal)
     */
    public boolean hasDantian() {
        return this != MORTAL;
    }

    public static Realm fromIndex(int index) {
        for (Realm realm : values()) {
            if (realm.index == index) {
                return realm;
            }
        }
        return MORTAL;
    }
}
