package com.abrinsky.castworks.foundry;

import java.util.List;
import java.util.Map;

/**
 * Deterministic molten alloy mixing rules for the Brick Crucible.
 * Supports both classic Zinc-based Brass and standalone vanilla-friendly alloys.
 */
public final class AlloyRegistry {
    public record AlloyRecipe(
            MetalType inputA,
            int ratioA,
            MetalType inputB,
            int ratioB,
            MetalType output
    ) {
        public int outputPerBatch() {
            return ratioA + ratioB;
        }
    }

    private static final List<AlloyRecipe> RECIPES = List.of(
            // Classic Brass: 1 Copper + 1 Zinc -> 2 Brass (per 10 mB step)
            new AlloyRecipe(MetalType.COPPER, 10, MetalType.ZINC, 10, MetalType.BRASS),
            // Vanilla-friendly Brass: 3 Copper + 1 Gold -> 4 Brass
            new AlloyRecipe(MetalType.COPPER, 30, MetalType.GOLD, 10, MetalType.BRASS),
            // Standalone Foundry Bronze: 3 Copper + 1 Iron -> 4 Bronze
            new AlloyRecipe(MetalType.COPPER, 30, MetalType.IRON, 10, MetalType.BRONZE)
    );

    private AlloyRegistry() {
    }

    public static List<AlloyRecipe> allRecipes() {
        return RECIPES;
    }

    /**
     * Attempts to alloy any matching molten metals inside the given pool map in place.
     *
     * @param pool mutable map of MetalType to millibuckets currently in the crucible
     * @return total millibuckets of alloy newly produced
     */
    public static int tryAlloy(Map<MetalType, Integer> pool) {
        if (pool == null || pool.size() < 2) {
            return 0;
        }
        int totalProduced = 0;
        boolean progress = true;
        while (progress) {
            progress = false;
            for (AlloyRecipe recipe : RECIPES) {
                int availA = pool.getOrDefault(recipe.inputA(), 0);
                int availB = pool.getOrDefault(recipe.inputB(), 0);
                if (availA >= recipe.ratioA() && availB >= recipe.ratioB()) {
                    int batches = Math.min(availA / recipe.ratioA(), availB / recipe.ratioB());
                    if (batches > 0) {
                        int usedA = batches * recipe.ratioA();
                        int usedB = batches * recipe.ratioB();
                        int produced = batches * recipe.outputPerBatch();

                        int remA = availA - usedA;
                        if (remA <= 0) {
                            pool.remove(recipe.inputA());
                        } else {
                            pool.put(recipe.inputA(), remA);
                        }

                        int remB = availB - usedB;
                        if (remB <= 0) {
                            pool.remove(recipe.inputB());
                        } else {
                            pool.put(recipe.inputB(), remB);
                        }

                        pool.merge(recipe.output(), produced, Integer::sum);
                        totalProduced += produced;
                        progress = true;
                    }
                }
            }
        }
        return totalProduced;
    }
}
