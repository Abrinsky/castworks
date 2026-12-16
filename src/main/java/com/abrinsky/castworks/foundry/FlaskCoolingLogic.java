package com.abrinsky.castworks.foundry;

/**
 * Pure-Java state machine and cooling/shakeout math for the Sand Flask.
 */
public final class FlaskCoolingLogic {
    public static final int DEFAULT_BASE_COOLING_TICKS = 140; // 7 seconds
    public static final int DEFAULT_FAST_COOLING_TICKS = 40;  // 2 seconds
    public static final double DEFAULT_GREEN_SAND_RETURN_CHANCE = 0.90;

    private FlaskCoolingLogic() {
    }

    /**
     * Computes the total cooling ticks needed based on whether a cold block or water is adjacent.
     */
    public static int computeCoolingDuration(boolean hasColdNeighbor, int baseCoolingTicks, int fastCoolingTicks) {
        int safeBase = Math.max(20, baseCoolingTicks);
        int safeFast = Math.max(10, Math.min(safeBase, fastCoolingTicks));
        return hasColdNeighbor ? safeFast : safeBase;
    }

    /**
     * Advances cooling progress by one tick and returns true when solidification finishes.
     */
    public static boolean isCooled(int elapsedTicks, int targetTicks) {
        return targetTicks <= 0 || elapsedTicks >= targetTicks;
    }

    /**
     * Computes cooling progress fraction in [0.0, 1.0].
     */
    public static double coolingProgress(int elapsedTicks, int targetTicks) {
        if (targetTicks <= 0) {
            return 1.0;
        }
        return Math.max(0.0, Math.min(1.0, (double) elapsedTicks / targetTicks));
    }

    /**
     * Computes the number of sprue scrap nuggets returned on shakeout.
     */
    public static int computeSprueNuggets(PatternType pattern, int excessMb) {
        int totalSprueMb = (pattern != null ? pattern.sprueReturnMb() : 0) + Math.max(0, excessMb);
        return totalSprueMb / MetalType.NUGGET_MB;
    }

    /**
     * Determines whether the Green Sand is returned intact on shakeout given a uniform roll in [0.0, 1.0).
     */
    public static boolean shouldReturnGreenSand(double randomRoll, double returnChance) {
        double clampedChance = Math.max(0.0, Math.min(1.0, returnChance));
        return randomRoll < clampedChance;
    }
}
