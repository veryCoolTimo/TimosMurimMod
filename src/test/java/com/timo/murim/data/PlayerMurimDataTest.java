package com.timo.murim.data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PlayerMurimData
 * Tests all formulas from MVP doc
 */
class PlayerMurimDataTest {

    private PlayerMurimData data;

    @BeforeEach
    void setUp() {
        data = new PlayerMurimData();
    }

    @Nested
    @DisplayName("Initial State (Mortal)")
    class InitialState {

        @Test
        @DisplayName("New player starts as Mortal")
        void startsAsMortal() {
            assertEquals(Realm.MORTAL, data.getRealm());
        }

        @Test
        @DisplayName("Mortal has no Qi")
        void mortalHasNoQi() {
            assertEquals(0, data.getQiMax());
            assertEquals(0, data.getQiCurrent());
        }

        @Test
        @DisplayName("Mortal has no dantian")
        void mortalHasNoDantian() {
            assertEquals(DantianLocation.NONE, data.getDantianLocation());
        }

        @Test
        @DisplayName("Mortal has base stability")
        void mortalHasBaseStability() {
            assertEquals(PlayerMurimData.BASE_STABILITY, data.getStability());
        }
    }

    @Nested
    @DisplayName("Dantian Formation")
    class DantianFormation {

        @Test
        @DisplayName("Form lower dantian successfully")
        void formLowerDantian() {
            data.formDantian(DantianLocation.LOWER, false);

            assertEquals(Realm.DANTIAN_SEED, data.getRealm());
            assertEquals(DantianLocation.LOWER, data.getDantianLocation());
            assertEquals(DantianState.HEALTHY, data.getDantianState());
            assertEquals(1, data.getSeedLevel());
        }

        @Test
        @DisplayName("Form cracked dantian")
        void formCrackedDantian() {
            data.formDantian(DantianLocation.MIDDLE, true);

            assertEquals(DantianState.CRACKED, data.getDantianState());
        }

        @Test
        @DisplayName("Cannot form dantian twice")
        void cannotFormTwice() {
            data.formDantian(DantianLocation.LOWER, false);
            DantianLocation original = data.getDantianLocation();

            data.formDantian(DantianLocation.UPPER, false);

            assertEquals(original, data.getDantianLocation());
        }
    }

    @Nested
    @DisplayName("Qi Max Calculations")
    class QiMaxCalculations {

        @Test
        @DisplayName("Dantian Seed base Qi max: 50 + (seedLevel * 10)")
        void dantianSeedQiMax() {
            data.formDantian(DantianLocation.MIDDLE, false);  // No multiplier
            data.setSeedLevel(1);

            // Base 50 + (1 * 10) = 60
            assertEquals(60, data.getQiMax());

            data.setSeedLevel(5);
            // Base 50 + (5 * 10) = 100
            assertEquals(100, data.getQiMax());
        }

        @Test
        @DisplayName("Lower dantian gives +20% Qi max")
        void lowerDantianBonus() {
            data.formDantian(DantianLocation.LOWER, false);
            data.setSeedLevel(1);

            // (50 + 10) * 1.2 = 72
            assertEquals(72, data.getQiMax());
        }

        @Test
        @DisplayName("Cracked dantian reduces Qi max by 20%")
        void crackedReducesQiMax() {
            data.formDantian(DantianLocation.MIDDLE, false);
            data.setSeedLevel(1);
            int healthyMax = data.getQiMax();

            data.setDantianState(DantianState.CRACKED);

            // 60 * 0.8 = 48
            assertEquals(Math.round(healthyMax * 0.8f), data.getQiMax());
        }

        @Test
        @DisplayName("Broken dantian has zero Qi max")
        void brokenHasNoQi() {
            data.formDantian(DantianLocation.MIDDLE, false);
            data.setDantianState(DantianState.BROKEN);

            assertEquals(0, data.getQiMax());
        }
    }

    @Nested
    @DisplayName("Qi Regeneration")
    class QiRegeneration {

        @BeforeEach
        void formDantian() {
            data.formDantian(DantianLocation.MIDDLE, false);
        }

        @Test
        @DisplayName("Base regen is 1.0 per second")
        void baseRegen() {
            float regen = data.getQiRegen(false);
            assertEquals(1.0f, regen, 0.01f);
        }

        @Test
        @DisplayName("Meditation adds +5.0 regen")
        void meditationBonus() {
            float regen = data.getQiRegen(true);
            assertEquals(6.0f, regen, 0.01f);
        }

        @Test
        @DisplayName("Cracked dantian reduces regen by 30%")
        void crackedReducesRegen() {
            data.setDantianState(DantianState.CRACKED);
            float regen = data.getQiRegen(false);

            assertEquals(0.7f, regen, 0.01f);
        }

        @Test
        @DisplayName("Broken dantian has no regen")
        void brokenNoRegen() {
            data.setDantianState(DantianState.BROKEN);
            assertEquals(0, data.getQiRegen(false), 0.01f);
        }
    }

    @Nested
    @DisplayName("Qi Consumption")
    class QiConsumption {

        @BeforeEach
        void setUp() {
            data.formDantian(DantianLocation.MIDDLE, false);
            data.setQiCurrent(50);
        }

        @Test
        @DisplayName("Consume Qi successfully")
        void consumeSuccess() {
            assertTrue(data.consumeQi(20));
            assertEquals(30, data.getQiCurrent(), 0.01f);
        }

        @Test
        @DisplayName("Cannot consume more than available")
        void consumeFail() {
            assertFalse(data.consumeQi(100));
            assertEquals(50, data.getQiCurrent(), 0.01f);  // Unchanged
        }
    }

    @Nested
    @DisplayName("Stability System")
    class StabilitySystem {

        @Test
        @DisplayName("Max stability includes body bonus")
        void maxStabilityWithBody() {
            // Base 50 + (bodyLevel * 2)
            assertEquals(50, data.getMaxStability());

            // Simulate body level 10
            for (int i = 0; i < 1000; i++) {
                data.addBodyXp(1);
            }
            assertEquals(10, data.getBodyLevel());
            assertEquals(70, data.getMaxStability());  // 50 + 20
        }

        @Test
        @DisplayName("Lower dantian adds +10 stability")
        void lowerDantianStabilityBonus() {
            data.formDantian(DantianLocation.LOWER, false);
            assertEquals(60, data.getMaxStability());  // 50 + 10
        }

        @Test
        @DisplayName("Crack threshold is 20 for lower/middle, 25 for upper")
        void crackThresholds() {
            assertEquals(20, DantianLocation.LOWER.getCrackThreshold());
            assertEquals(20, DantianLocation.MIDDLE.getCrackThreshold());
            assertEquals(25, DantianLocation.UPPER.getCrackThreshold());
        }
    }

    @Nested
    @DisplayName("Body & Insight XP")
    class BodyInsightXp {

        @Test
        @DisplayName("Body XP per damage is 2x damage")
        void bodyXpFromDamage() {
            data.addBodyXp(10 * PlayerMurimData.BODY_XP_PER_DAMAGE);  // 10 damage
            assertEquals(20, data.getBodyXp());
        }

        @Test
        @DisplayName("Body levels up at 100 XP")
        void bodyLeveling() {
            data.addBodyXp(250);
            assertEquals(2, data.getBodyLevel());
        }

        @Test
        @DisplayName("Upper dantian gives +30% insight gain")
        void upperDantianInsightBonus() {
            data.formDantian(DantianLocation.UPPER, false);
            data.addInsightXp(100);

            assertEquals(130, data.getInsightXp());  // 100 * 1.3
        }

        @Test
        @DisplayName("Insight multiplier for mastery XP")
        void insightMasteryMultiplier() {
            assertEquals(1.0f, data.getMasteryXpMultiplier(), 0.01f);

            data.addInsightXp(500);  // Level 5
            assertEquals(1.5f, data.getMasteryXpMultiplier(), 0.01f);
        }
    }

    @Nested
    @DisplayName("Mastery Levels")
    class MasteryLevels {

        @Test
        @DisplayName("XP thresholds are correct")
        void xpThresholds() {
            assertEquals(0, MasteryLevel.NOVICE.getXpThreshold());
            assertEquals(100, MasteryLevel.ADEPT.getXpThreshold());
            assertEquals(400, MasteryLevel.MASTER.getXpThreshold());
        }

        @Test
        @DisplayName("Level from XP calculation")
        void levelFromXp() {
            assertEquals(MasteryLevel.NOVICE, MasteryLevel.fromXp(0));
            assertEquals(MasteryLevel.NOVICE, MasteryLevel.fromXp(99));
            assertEquals(MasteryLevel.ADEPT, MasteryLevel.fromXp(100));
            assertEquals(MasteryLevel.ADEPT, MasteryLevel.fromXp(399));
            assertEquals(MasteryLevel.MASTER, MasteryLevel.fromXp(400));
            assertEquals(MasteryLevel.MASTER, MasteryLevel.fromXp(1000));
        }
    }

    @Nested
    @DisplayName("Realm Breakthrough")
    class RealmBreakthrough {

        @BeforeEach
        void setUp() {
            data.formDantian(DantianLocation.MIDDLE, false);
        }

        @Test
        @DisplayName("Cannot breakthrough without requirements")
        void cannotBreakthroughWithoutReqs() {
            assertFalse(data.canBreakthrough());
        }

        @Test
        @DisplayName("Can breakthrough with body 5 and insight 5")
        void canBreakthroughWithReqs() {
            data.addBodyXp(500);   // Level 5
            data.addInsightXp(500); // Level 5

            assertTrue(data.canBreakthrough());
        }

        @Test
        @DisplayName("Breakthrough advances realm")
        void breakthroughAdvancesRealm() {
            data.addBodyXp(500);
            data.addInsightXp(500);

            assertTrue(data.breakthrough());
            assertEquals(Realm.QI_CIRCULATION, data.getRealm());
        }
    }

    @Nested
    @DisplayName("Seed Level Growth")
    class SeedLevelGrowth {

        @Test
        @DisplayName("XP to next level formula: 50 * 1.3^level")
        void xpToNextLevel() {
            data.formDantian(DantianLocation.MIDDLE, false);

            // Level 1: 50 * 1.3^1 = 65
            assertEquals(65, data.getSeedXpToNextLevel());

            data.setSeedLevel(5);
            // Level 5: 50 * 1.3^5 = 185.6 ≈ 185
            assertEquals(185, data.getSeedXpToNextLevel());
        }
    }

    @Nested
    @DisplayName("Dantian Location Bonuses")
    class DantianLocationBonuses {

        @Test
        @DisplayName("Lower: +20% qi max, +10 stability, +5 advanced cost")
        void lowerBonuses() {
            assertEquals(1.2f, DantianLocation.LOWER.getQiMaxMultiplier());
            assertEquals(10, DantianLocation.LOWER.getStabilityBonus());
            assertEquals(5, DantianLocation.LOWER.getAdvancedTechniqueCostBonus());
        }

        @Test
        @DisplayName("Middle: -20% steps CD, -0.05s endlag, +30% stability decay")
        void middleBonuses() {
            assertEquals(0.8f, DantianLocation.MIDDLE.getStepsCooldownMultiplier());
            assertEquals(0.05f, DantianLocation.MIDDLE.getEndlagReduction());
            assertEquals(1.3f, DantianLocation.MIDDLE.getStabilityDecayMultiplier());
        }

        @Test
        @DisplayName("Upper: +30% insight, +10% crit, crack at <25 stability")
        void upperBonuses() {
            assertEquals(1.3f, DantianLocation.UPPER.getInsightGainMultiplier());
            assertEquals(0.1f, DantianLocation.UPPER.getCritBonus());
            assertEquals(25, DantianLocation.UPPER.getCrackThreshold());
        }
    }

    @Nested
    @DisplayName("Combat Lock")
    class CombatLock {

        @Test
        @DisplayName("Not in combat initially")
        void notInCombatInitially() {
            assertFalse(data.isInCombat());
        }

        @Test
        @DisplayName("In combat after mark")
        void inCombatAfterMark() {
            data.markCombat();
            assertTrue(data.isInCombat());
        }
    }
}
