package com.timo.murim.data;

/**
 * Technique mastery levels
 */
public enum MasteryLevel {
    NOVICE(0, "Novice", 0),
    ADEPT(1, "Adept", 100),
    MASTER(2, "Master", 400);  // 100 + 300

    private final int index;
    private final String displayName;
    private final int xpThreshold;

    MasteryLevel(int index, String displayName, int xpThreshold) {
        this.index = index;
        this.displayName = displayName;
        this.xpThreshold = xpThreshold;
    }

    public int getIndex() {
        return index;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getXpThreshold() {
        return xpThreshold;
    }

    /**
     * Get mastery level from XP amount
     */
    public static MasteryLevel fromXp(int xp) {
        if (xp >= MASTER.xpThreshold) return MASTER;
        if (xp >= ADEPT.xpThreshold) return ADEPT;
        return NOVICE;
    }

    /**
     * XP needed for next level (0 if already master)
     */
    public int xpToNextLevel(int currentXp) {
        return switch (this) {
            case NOVICE -> ADEPT.xpThreshold - currentXp;
            case ADEPT -> MASTER.xpThreshold - currentXp;
            case MASTER -> 0;
        };
    }

    public static MasteryLevel fromIndex(int index) {
        for (MasteryLevel level : values()) {
            if (level.index == index) {
                return level;
            }
        }
        return NOVICE;
    }
}
