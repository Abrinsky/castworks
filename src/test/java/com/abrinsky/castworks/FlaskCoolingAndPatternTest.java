package com.abrinsky.castworks;

import com.abrinsky.castworks.foundry.FlaskCoolingLogic;
import com.abrinsky.castworks.foundry.MetalType;
import com.abrinsky.castworks.foundry.PatternType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlaskCoolingAndPatternTest {

    @Test
    void coldNeighborAcceleratesCooling() {
        int ambient = FlaskCoolingLogic.computeCoolingDuration(false, 140, 40);
        int fast = FlaskCoolingLogic.computeCoolingDuration(true, 140, 40);

        assertEquals(140, ambient);
        assertEquals(40, fast);
        assertFalse(FlaskCoolingLogic.isCooled(39, fast));
        assertTrue(FlaskCoolingLogic.isCooled(40, fast));
        assertEquals(0.5, FlaskCoolingLogic.coolingProgress(20, fast), 1e-6);
    }

    @Test
    void shakeoutSprueAndGreenSandRecoveryBehaveCorrectly() {
        assertEquals(0, FlaskCoolingLogic.computeSprueNuggets(PatternType.INGOT, 0));
        assertEquals(1, FlaskCoolingLogic.computeSprueNuggets(PatternType.PICKAXE_HEAD, 0));
        assertEquals(3, FlaskCoolingLogic.computeSprueNuggets(PatternType.GEAR, 20));

        assertTrue(FlaskCoolingLogic.shouldReturnGreenSand(0.0, 0.90));
        assertTrue(FlaskCoolingLogic.shouldReturnGreenSand(0.89, 0.90));
        assertFalse(FlaskCoolingLogic.shouldReturnGreenSand(0.90, 0.90));
        assertFalse(FlaskCoolingLogic.shouldReturnGreenSand(0.99, 0.90));
    }

    @Test
    void nonIngotPatternsSaveRoughlyTwentyFivePercentMetal() {
        for (PatternType pattern : PatternType.values()) {
            if (pattern == PatternType.INGOT) {
                assertEquals(0.0, pattern.savingsPercent(), 1e-6);
            } else {
                assertTrue(pattern.savingsPercent() >= 20.0 && pattern.savingsPercent() <= 30.0,
                        "Expected 20-30% savings for " + pattern + ", got " + pattern.savingsPercent());
            }
        }
    }

    @Test
    void patternMetalCompatibilityRules() {
        assertTrue(PatternType.HOPPER.supportsMetal(MetalType.IRON));
        assertFalse(PatternType.HOPPER.supportsMetal(MetalType.COPPER));

        assertTrue(PatternType.PICKAXE_HEAD.supportsMetal(MetalType.IRON));
        assertTrue(PatternType.PICKAXE_HEAD.supportsMetal(MetalType.GOLD));
        assertTrue(PatternType.PICKAXE_HEAD.supportsMetal(MetalType.BRONZE));
        assertFalse(PatternType.PICKAXE_HEAD.supportsMetal(MetalType.ZINC));

        for (MetalType metal : MetalType.values()) {
            assertTrue(PatternType.INGOT.supportsMetal(metal));
            assertTrue(PatternType.PLATE.supportsMetal(metal));
            assertTrue(PatternType.GEAR.supportsMetal(metal));
        }
    }

    @Test
    void metalFormattingIsHumanReadable() {
        assertEquals("0 mB", MetalType.formatAmount(0));
        assertEquals("90 mB (1 ingot)", MetalType.formatAmount(90));
        assertEquals("200 mB (2 ingots, 2 nuggets)", MetalType.formatAmount(200));
        assertEquals("10 mB (1 nugget)", MetalType.formatAmount(10));
    }
}
