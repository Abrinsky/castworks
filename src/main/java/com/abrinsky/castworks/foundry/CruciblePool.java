package com.abrinsky.castworks.foundry;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Pure-Java molten metal pool for the Brick Crucible.
 * Tracks molten metals up to a fixed capacity, triggers alloys, and handles ladle scooping.
 */
public final class CruciblePool {
    public static final int DEFAULT_CAPACITY_MB = 2880; // 32 ingots (fits full anvils and large alloy batches)

    private final int capacityMb;
    private final EnumMap<MetalType, Integer> metals = new EnumMap<>(MetalType.class);

    public CruciblePool(int capacityMb) {
        this.capacityMb = Math.max(MetalType.INGOT_MB, capacityMb);
    }

    public CruciblePool() {
        this(DEFAULT_CAPACITY_MB);
    }

    public int capacityMb() {
        return capacityMb;
    }

    public int totalMb() {
        int sum = 0;
        for (int amount : metals.values()) {
            sum += amount;
        }
        return sum;
    }

    public int freeSpaceMb() {
        return Math.max(0, capacityMb - totalMb());
    }

    public boolean isEmpty() {
        return totalMb() <= 0;
    }

    public int getAmount(MetalType type) {
        return metals.getOrDefault(type, 0);
    }

    public Map<MetalType, Integer> snapshot() {
        return Map.copyOf(metals);
    }

    public boolean canAccept(int amountMb) {
        return amountMb > 0 && freeSpaceMb() >= amountMb;
    }

    /**
     * Adds molten metal to the pool and automatically attempts alloy reactions.
     *
     * @return amount actually accepted in mB
     */
    public int addMetal(MetalType type, int amountMb) {
        if (type == null || amountMb <= 0) {
            return 0;
        }
        int accepted = Math.min(amountMb, freeSpaceMb());
        if (accepted <= 0) {
            return 0;
        }
        metals.merge(type, accepted, Integer::sum);
        AlloyRegistry.tryAlloy(metals);
        return accepted;
    }

    /**
     * Returns the metal with the largest volume in the crucible, preferring alloys on ties.
     */
    public Optional<MetalType> dominantMetal() {
        MetalType best = null;
        int bestAmount = 0;
        for (Map.Entry<MetalType, Integer> entry : metals.entrySet()) {
            int amt = entry.getValue();
            if (amt > bestAmount || (amt == bestAmount && amt > 0 && best != null && entry.getKey().isAlloy() && !best.isAlloy())) {
                best = entry.getKey();
                bestAmount = amt;
            }
        }
        return Optional.ofNullable(best);
    }

    /**
     * Extracts up to maxMb of a specific metal from the pool.
     */
    public int extract(MetalType type, int maxMb) {
        if (type == null || maxMb <= 0) {
            return 0;
        }
        int current = metals.getOrDefault(type, 0);
        if (current <= 0) {
            return 0;
        }
        int taken = Math.min(current, maxMb);
        int rem = current - taken;
        if (rem <= 0) {
            metals.remove(type);
        } else {
            metals.put(type, rem);
        }
        return taken;
    }

    public void clear() {
        metals.clear();
    }

    public void loadRaw(Map<MetalType, Integer> entries) {
        metals.clear();
        for (Map.Entry<MetalType, Integer> entry : entries.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0) {
                metals.put(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * Returns fill level 0..3 for visual blockstate display.
     */
    public int visualLevel() {
        int total = totalMb();
        if (total <= 0) {
            return 0;
        }
        double ratio = (double) total / capacityMb;
        if (ratio < 0.34) {
            return 1;
        }
        if (ratio < 0.67) {
            return 2;
        }
        return 3;
    }
}
