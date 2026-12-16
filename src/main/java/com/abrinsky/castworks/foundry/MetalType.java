package com.abrinsky.castworks.foundry;

import java.util.Locale;
import java.util.Optional;

/**
 * Starter molten metals and alloys supported by Castworks Wave 1.
 * Unit system: 1 ingot = 90 mB, 1 nugget = 10 mB, 1 block = 810 mB.
 */
public enum MetalType {
    COPPER("copper", "Copper", 0xD97845, 0xFF7B29, false),
    IRON("iron", "Iron", 0xD4D4D4, 0xFF9642, false),
    GOLD("gold", "Gold", 0xF2C94C, 0xFFCC33, false),
    ZINC("zinc", "Zinc", 0xB8C7BE, 0xFFD07A, false),
    BRASS("brass", "Brass", 0xE0B341, 0xFFB833, true),
    BRONZE("bronze", "Bronze", 0xB87333, 0xFF8C2B, true);

    public static final int NUGGET_MB = 10;
    public static final int INGOT_MB = 90;
    public static final int BLOCK_MB = 810;

    private final String id;
    private final String displayName;
    private final int solidColorRgb;
    private final int moltenColorRgb;
    private final boolean alloy;

    MetalType(String id, String displayName, int solidColorRgb, int moltenColorRgb, boolean alloy) {
        this.id = id;
        this.displayName = displayName;
        this.solidColorRgb = solidColorRgb;
        this.moltenColorRgb = moltenColorRgb;
        this.alloy = alloy;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public int solidColorRgb() {
        return solidColorRgb;
    }

    public int moltenColorRgb() {
        return moltenColorRgb;
    }

    public boolean isAlloy() {
        return alloy;
    }

    public static Optional<MetalType> byId(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        String normalized = raw.toLowerCase(Locale.ROOT);
        for (MetalType type : values()) {
            if (type.id.equals(normalized)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    public static String formatAmount(int amountMb) {
        if (amountMb <= 0) {
            return "0 mB";
        }
        int ingots = amountMb / INGOT_MB;
        int rem = amountMb % INGOT_MB;
        int nuggets = rem / NUGGET_MB;
        int leftover = rem % NUGGET_MB;

        StringBuilder sb = new StringBuilder();
        sb.append(amountMb).append(" mB");
        if (ingots > 0 || nuggets > 0) {
            sb.append(" (");
            boolean needSep = false;
            if (ingots > 0) {
                sb.append(ingots).append(ingots == 1 ? " ingot" : " ingots");
                needSep = true;
            }
            if (nuggets > 0) {
                if (needSep) {
                    sb.append(", ");
                }
                sb.append(nuggets).append(nuggets == 1 ? " nugget" : " nuggets");
                needSep = true;
            }
            if (leftover > 0) {
                if (needSep) {
                    sb.append(", ");
                }
                sb.append(leftover).append(" mB");
            }
            sb.append(")");
        }
        return sb.toString();
    }
}
