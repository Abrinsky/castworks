package com.abrinsky.castworks;

import com.abrinsky.castworks.foundry.FlaskCoolingLogic;
import com.abrinsky.castworks.foundry.ScrapRecoveryMath;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server configuration for Castworks foundry balancing.
 * Automatically exposed in the NeoForge Mods Config screen.
 */
public final class CastworksConfig {
    public static final ModConfigSpec SERVER_SPEC;
    public static final Server SERVER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SERVER = new Server(builder);
        SERVER_SPEC = builder.build();
    }

    private CastworksConfig() {
    }

    public static double getScrapRecoveryRate() {
        return SERVER_SPEC.isLoaded() ? SERVER.scrapRecoveryRate.get() : ScrapRecoveryMath.DEFAULT_BASE_RECOVERY;
    }

    public static double getScrapMinDurabilityFloor() {
        return SERVER_SPEC.isLoaded() ? SERVER.scrapMinDurabilityFloor.get() : ScrapRecoveryMath.DEFAULT_MIN_FLOOR;
    }

    public static int getBaseCoolingTicks() {
        return SERVER_SPEC.isLoaded() ? SERVER.baseCoolingTicks.get() : FlaskCoolingLogic.DEFAULT_BASE_COOLING_TICKS;
    }

    public static int getFastCoolingTicks() {
        return SERVER_SPEC.isLoaded() ? SERVER.fastCoolingTicks.get() : FlaskCoolingLogic.DEFAULT_FAST_COOLING_TICKS;
    }

    public static double getMeltingSpeedMultiplier() {
        return SERVER_SPEC.isLoaded() ? SERVER.meltingSpeedMultiplier.get() : 1.0;
    }

    public static double getGreenSandReturnChance() {
        return SERVER_SPEC.isLoaded() ? SERVER.greenSandReturnChance.get() : FlaskCoolingLogic.DEFAULT_GREEN_SAND_RETURN_CHANCE;
    }

    /**
     * Pure-Java helper to compute effective ticks to melt one item given base ticks, heat multiplier, and config multiplier.
     */
    public static int computeEffectiveMeltingTicks(int baseTicks, double heatMultiplier, double configSpeedMultiplier) {
        double safeHeat = Math.max(0.25, heatMultiplier);
        double safeConfig = Math.max(0.25, configSpeedMultiplier);
        return Math.max(5, (int) Math.round(baseTicks / (safeHeat * safeConfig)));
    }

    public static final class Server {
        public final ModConfigSpec.DoubleValue scrapRecoveryRate;
        public final ModConfigSpec.DoubleValue scrapMinDurabilityFloor;
        public final ModConfigSpec.IntValue baseCoolingTicks;
        public final ModConfigSpec.IntValue fastCoolingTicks;
        public final ModConfigSpec.DoubleValue meltingSpeedMultiplier;
        public final ModConfigSpec.DoubleValue greenSandReturnChance;

        Server(ModConfigSpec.Builder builder) {
            builder.push("scrap_recovery");
            scrapRecoveryRate = builder
                    .comment("Fraction of original metal recovered when remelting intact scrap or gear in a Brick Crucible (0.75 to 0.85 recommended).")
                    .translation("castworks.configuration.scrapRecoveryRate")
                    .defineInRange("scrapRecoveryRate", ScrapRecoveryMath.DEFAULT_BASE_RECOVERY, 0.50, 1.0);
            scrapMinDurabilityFloor = builder
                    .comment("Minimum fraction of original metal recovered even from nearly broken mob-farm armor and tools.")
                    .translation("castworks.configuration.scrapMinDurabilityFloor")
                    .defineInRange("scrapMinDurabilityFloor", ScrapRecoveryMath.DEFAULT_MIN_FLOOR, 0.10, 0.80);
            builder.pop();

            builder.push("foundry");
            baseCoolingTicks = builder
                    .comment("Ticks required for a poured Sand Flask to cool in ambient air (140 ticks = 7 seconds).")
                    .translation("castworks.configuration.baseCoolingTicks")
                    .defineInRange("baseCoolingTicks", FlaskCoolingLogic.DEFAULT_BASE_COOLING_TICKS, 20, 1200);
            fastCoolingTicks = builder
                    .comment("Ticks required for a poured Sand Flask to cool next to water, ice, snow, or a fan (40 ticks = 2 seconds).")
                    .translation("castworks.configuration.fastCoolingTicks")
                    .defineInRange("fastCoolingTicks", FlaskCoolingLogic.DEFAULT_FAST_COOLING_TICKS, 10, 600);
            meltingSpeedMultiplier = builder
                    .comment("Global multiplier for Brick Crucible melting speed (higher is faster).")
                    .translation("castworks.configuration.meltingSpeedMultiplier")
                    .defineInRange("meltingSpeedMultiplier", 1.0, 0.25, 5.0);
            greenSandReturnChance = builder
                    .comment("Chance for a Sand Flask to return its Green Sand intact on shakeout (0.90 = 90 percent).")
                    .translation("castworks.configuration.greenSandReturnChance")
                    .defineInRange("greenSandReturnChance", FlaskCoolingLogic.DEFAULT_GREEN_SAND_RETURN_CHANCE, 0.0, 1.0);
            builder.pop();
        }
    }
}
