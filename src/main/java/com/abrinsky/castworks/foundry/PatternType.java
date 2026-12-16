package com.abrinsky.castworks.foundry;

import java.util.Locale;
import java.util.Optional;

/**
 * Reusable sand-casting patterns for Wave 1.
 * Non-ingot patterns cost roughly 22 to 26 percent less metal than vanilla crafting
 * and yield 1 automatic sprue scrap nugget on shakeout.
 */
public enum PatternType {
    INGOT("ingot", "Ingot", 90, 90, 0),
    PICKAXE_HEAD("pickaxe_head", "Pickaxe Head", 200, 270, 10),
    AXE_HEAD("axe_head", "Axe Head", 200, 270, 10),
    SHOVEL_HEAD("shovel_head", "Shovel Head", 70, 90, 10),
    SWORD_BLADE("sword_blade", "Sword Blade", 140, 180, 10),
    PLATE("plate", "Plate", 70, 90, 10),
    GEAR("gear", "Gear", 270, 360, 10),
    HOPPER("hopper", "Hopper", 340, 450, 10);

    private final String id;
    private final String displayName;
    private final int requiredMb;
    private final int vanillaEquivalentMb;
    private final int sprueReturnMb;

    PatternType(String id, String displayName, int requiredMb, int vanillaEquivalentMb, int sprueReturnMb) {
        this.id = id;
        this.displayName = displayName;
        this.requiredMb = requiredMb;
        this.vanillaEquivalentMb = vanillaEquivalentMb;
        this.sprueReturnMb = sprueReturnMb;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public int requiredMb() {
        return requiredMb;
    }

    public int vanillaEquivalentMb() {
        return vanillaEquivalentMb;
    }

    public int sprueReturnMb() {
        return sprueReturnMb;
    }

    /**
     * Net metal represented by the finished cast part after the automatic sprue nugget
     * is accounted for inside requiredMb. Remelting is bounded by this value so
     * remelt(output) + sprueReturnMb <= requiredMb for all valid recovery rates.
     */
    public int netPartMetalMb() {
        return Math.max(0, requiredMb - sprueReturnMb);
    }

    public double savingsPercent() {
        if (vanillaEquivalentMb <= 0 || requiredMb >= vanillaEquivalentMb) {
            return 0.0;
        }
        return ((double) (vanillaEquivalentMb - requiredMb) / vanillaEquivalentMb) * 100.0;
    }

    public boolean supportsMetal(MetalType metal) {
        if (metal == null) {
            return false;
        }
        return switch (this) {
            case INGOT, PLATE, GEAR -> true;
            case PICKAXE_HEAD, AXE_HEAD, SHOVEL_HEAD, SWORD_BLADE ->
                    metal == MetalType.IRON || metal == MetalType.GOLD || metal == MetalType.BRONZE;
            case HOPPER -> metal == MetalType.IRON;
        };
    }

    public static Optional<PatternType> byId(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        String normalized = raw.toLowerCase(Locale.ROOT);
        for (PatternType type : values()) {
            if (type.id.equals(normalized)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
