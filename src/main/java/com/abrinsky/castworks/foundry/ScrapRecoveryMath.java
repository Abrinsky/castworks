package com.abrinsky.castworks.foundry;

/**
 * Pure-Java math for scrap and mob-farm gear remelting recovery.
 * Guarantees 75 to 85 percent default recovery on intact scrap and a smooth
 * durability curve with a configurable minimum floor (default 50 percent)
 * even on nearly broken mob-farm armor and tools.
 */
public final class ScrapRecoveryMath {
    public static final double DEFAULT_BASE_RECOVERY = 0.80;
    public static final double DEFAULT_MIN_FLOOR = 0.50;

    private ScrapRecoveryMath() {
    }

    /**
     * Computes recovered millibuckets for a scrap item given its original metal cost in mB.
     *
     * @param baseMetalMb        full crafting metal cost in mB (e.g. 720 mB for an iron chestplate)
     * @param damage             current item damage (0 = undamaged, maxDamage = broken)
     * @param maxDamage          item max durability (0 if non-damageable scrap like rails or hoppers)
     * @param baseRecoveryRate   configured recovery rate for undamaged scrap (e.g. 0.75 to 0.85)
     * @param minDurabilityFloor minimum recovery fraction at 0 durability (e.g. 0.50)
     * @return recovered metal rounded to nearest nugget (10 mB), minimum 10 mB if baseMetalMb > 0
     */
    public static int computeRecoveredMb(
            int baseMetalMb,
            int damage,
            int maxDamage,
            double baseRecoveryRate,
            double minDurabilityFloor
    ) {
        if (baseMetalMb <= 0) {
            return 0;
        }
        double clampedBase = clamp(baseRecoveryRate, 0.10, 1.0);
        double clampedFloor = clamp(minDurabilityFloor, 0.10, clampedBase);

        double effectiveFraction;
        if (maxDamage <= 0) {
            effectiveFraction = clampedBase;
        } else {
            double remainingRatio = clamp(1.0 - ((double) Math.max(0, damage) / maxDamage), 0.0, 1.0);
            effectiveFraction = clampedFloor + (clampedBase - clampedFloor) * remainingRatio;
        }

        double rawMb = baseMetalMb * effectiveFraction;
        int roundedToNugget = (int) (Math.round(rawMb / MetalType.NUGGET_MB) * MetalType.NUGGET_MB);
        return Math.max(MetalType.NUGGET_MB, Math.min(baseMetalMb, roundedToNugget));
    }

    public static int computeRecoveredMb(int baseMetalMb, int damage, int maxDamage) {
        return computeRecoveredMb(baseMetalMb, damage, maxDamage, DEFAULT_BASE_RECOVERY, DEFAULT_MIN_FLOOR);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
