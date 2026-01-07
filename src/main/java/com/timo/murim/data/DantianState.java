package com.timo.murim.data;

/**
 * Dantian condition state
 */
public enum DantianState {
    HEALTHY(0, "Healthy"),
    CRACKED(1, "Cracked"),   // -20% qi_max, -30% qi_regen, no advanced techniques
    BROKEN(2, "Broken");     // No qi, no techniques, weakness/slowness debuffs

    private final int index;
    private final String displayName;

    DantianState(int index, String displayName) {
        this.index = index;
        this.displayName = displayName;
    }

    public int getIndex() {
        return index;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Qi max multiplier based on state
     */
    public float getQiMaxMultiplier() {
        return switch (this) {
            case HEALTHY -> 1.0f;
            case CRACKED -> 0.8f;  // -20%
            case BROKEN -> 0.0f;   // No qi
        };
    }

    /**
     * Qi regen multiplier based on state
     */
    public float getQiRegenMultiplier() {
        return switch (this) {
            case HEALTHY -> 1.0f;
            case CRACKED -> 0.7f;  // -30%
            case BROKEN -> 0.0f;   // No regen
        };
    }

    /**
     * Can use techniques in this state
     */
    public boolean canUseTechniques() {
        return this != BROKEN;
    }

    /**
     * Can use advanced techniques in this state
     */
    public boolean canUseAdvancedTechniques() {
        return this == HEALTHY;
    }

    public static DantianState fromIndex(int index) {
        for (DantianState state : values()) {
            if (state.index == index) {
                return state;
            }
        }
        return HEALTHY;
    }
}
