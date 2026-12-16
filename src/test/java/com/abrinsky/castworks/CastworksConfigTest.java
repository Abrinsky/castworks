package com.abrinsky.castworks;

import com.abrinsky.castworks.foundry.FlaskCoolingLogic;
import com.abrinsky.castworks.foundry.ScrapRecoveryMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CastworksConfigTest {

    @Test
    void fallbackDefaultsMatchFoundryConstantsWhenSpecNotLoaded() {
        assertEquals(ScrapRecoveryMath.DEFAULT_BASE_RECOVERY, CastworksConfig.getScrapRecoveryRate(), 1e-6);
        assertEquals(ScrapRecoveryMath.DEFAULT_MIN_FLOOR, CastworksConfig.getScrapMinDurabilityFloor(), 1e-6);
        assertEquals(FlaskCoolingLogic.DEFAULT_BASE_COOLING_TICKS, CastworksConfig.getBaseCoolingTicks());
        assertEquals(FlaskCoolingLogic.DEFAULT_FAST_COOLING_TICKS, CastworksConfig.getFastCoolingTicks());
        assertEquals(1.0, CastworksConfig.getMeltingSpeedMultiplier(), 1e-6);
        assertEquals(FlaskCoolingLogic.DEFAULT_GREEN_SAND_RETURN_CHANCE, CastworksConfig.getGreenSandReturnChance(), 1e-6);
    }

    @Test
    void effectiveMeltingTicksScaleWithHeatAndConfigSpeed() {
        // Campfire (1.0x) at default speed (1.0x) = 60 ticks
        assertEquals(60, CastworksConfig.computeEffectiveMeltingTicks(60, 1.0, 1.0));
        // Lava (2.0x) at default speed (1.0x) = 30 ticks
        assertEquals(30, CastworksConfig.computeEffectiveMeltingTicks(60, 2.0, 1.0));
        // Blaze Burner (2.5x) at 2.0x config speed = 12 ticks
        assertEquals(12, CastworksConfig.computeEffectiveMeltingTicks(60, 2.5, 2.0));
        // Minimum clamp prevents zero-tick instant loops
        assertTrue(CastworksConfig.computeEffectiveMeltingTicks(10, 10.0, 5.0) >= 5);
    }
}
