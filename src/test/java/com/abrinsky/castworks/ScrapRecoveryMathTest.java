package com.abrinsky.castworks;

import com.abrinsky.castworks.foundry.MetalType;
import com.abrinsky.castworks.foundry.ScrapRecoveryMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScrapRecoveryMathTest {

    @Test
    void intactNonDamageableScrapRecoversConfiguredRate() {
        // Minecart = 5 iron ingots = 450 mB. At 80% recovery -> 360 mB (4 ingots).
        int recovered = ScrapRecoveryMath.computeRecoveredMb(5 * MetalType.INGOT_MB, 0, 0, 0.80, 0.50);
        assertEquals(360, recovered);

        // At 75% recovery -> 337.5 mB -> rounds to 340 mB (34 nuggets).
        int recovered75 = ScrapRecoveryMath.computeRecoveredMb(5 * MetalType.INGOT_MB, 0, 0, 0.75, 0.50);
        assertEquals(340, recovered75);

        // At 85% recovery -> 382.5 mB -> rounds to 380 mB.
        int recovered85 = ScrapRecoveryMath.computeRecoveredMb(5 * MetalType.INGOT_MB, 0, 0, 0.85, 0.50);
        assertEquals(380, recovered85);
    }

    @Test
    void damagedMobFarmArmorNeverDropsBelowMinimumFloor() {
        // Iron chestplate = 8 ingots = 720 mB, maxDamage = 240.
        int baseCost = 8 * MetalType.INGOT_MB;

        // Full durability -> 80% = 576 -> 580 mB
        int pristine = ScrapRecoveryMath.computeRecoveredMb(baseCost, 0, 240, 0.80, 0.50);
        assertEquals(580, pristine);

        // Half durability -> 65% = 468 -> 470 mB
        int halfDamaged = ScrapRecoveryMath.computeRecoveredMb(baseCost, 120, 240, 0.80, 0.50);
        assertEquals(470, halfDamaged);

        // 1 durability left (damage 239 / 240) -> ~50.125% = 360.9 -> 360 mB (4 full ingots!)
        int nearlyBroken = ScrapRecoveryMath.computeRecoveredMb(baseCost, 239, 240, 0.80, 0.50);
        assertEquals(360, nearlyBroken);
        assertTrue(nearlyBroken >= baseCost / 2, "Should stay at or above 50% minimum floor");
    }

    @Test
    void smallScrapItemsYieldAtLeastOneNugget() {
        int railRecovered = ScrapRecoveryMath.computeRecoveredMb(30, 0, 0, 0.80, 0.50);
        assertEquals(20, railRecovered);

        int tinyRecovered = ScrapRecoveryMath.computeRecoveredMb(10, 99, 100, 0.80, 0.50);
        assertEquals(MetalType.NUGGET_MB, tinyRecovered);
    }

    @Test
    void zeroOrNegativeCostReturnsZero() {
        assertEquals(0, ScrapRecoveryMath.computeRecoveredMb(0, 0, 0));
        assertEquals(0, ScrapRecoveryMath.computeRecoveredMb(-90, 0, 0));
    }

    @Test
    void recoveryIsMonotonicWithDurability() {
        int baseCost = 5 * MetalType.INGOT_MB;
        int prev = Integer.MAX_VALUE;
        for (int dmg = 0; dmg <= 100; dmg += 10) {
            int val = ScrapRecoveryMath.computeRecoveredMb(baseCost, dmg, 100, 0.80, 0.50);
            assertTrue(val <= prev, "Recovery should decrease smoothly as damage increases");
            assertEquals(0, val % MetalType.NUGGET_MB, "Result must align to 10 mB nugget steps");
            prev = val;
        }
    }
}
