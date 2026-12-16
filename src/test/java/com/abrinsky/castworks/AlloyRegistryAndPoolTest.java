package com.abrinsky.castworks;

import com.abrinsky.castworks.foundry.AlloyRegistry;
import com.abrinsky.castworks.foundry.CruciblePool;
import com.abrinsky.castworks.foundry.MetalType;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlloyRegistryAndPoolTest {

    @Test
    void copperAndZincAlloyIntoBrassOneToOne() {
        Map<MetalType, Integer> pool = new EnumMap<>(MetalType.class);
        pool.put(MetalType.COPPER, 90);
        pool.put(MetalType.ZINC, 90);

        int produced = AlloyRegistry.tryAlloy(pool);
        assertEquals(180, produced);
        assertEquals(180, pool.getOrDefault(MetalType.BRASS, 0));
        assertFalse(pool.containsKey(MetalType.COPPER));
        assertFalse(pool.containsKey(MetalType.ZINC));
    }

    @Test
    void copperAndGoldAlloyIntoVanillaFriendlyBrassThreeToOne() {
        CruciblePool crucible = new CruciblePool();
        crucible.addMetal(MetalType.COPPER, 270);
        crucible.addMetal(MetalType.GOLD, 90);

        assertEquals(360, crucible.getAmount(MetalType.BRASS));
        assertEquals(0, crucible.getAmount(MetalType.COPPER));
        assertEquals(0, crucible.getAmount(MetalType.GOLD));
        assertEquals(Optional.of(MetalType.BRASS), crucible.dominantMetal());
    }

    @Test
    void copperAndIronAlloyIntoBronzeWithCleanRemainder() {
        CruciblePool crucible = new CruciblePool();
        crucible.addMetal(MetalType.COPPER, 100); // 3x30 = 90 used, 10 leftover
        crucible.addMetal(MetalType.IRON, 40);    // 3x10 = 30 used, 10 leftover

        assertEquals(120, crucible.getAmount(MetalType.BRONZE));
        assertEquals(10, crucible.getAmount(MetalType.COPPER));
        assertEquals(10, crucible.getAmount(MetalType.IRON));
        assertEquals(140, crucible.totalMb());
    }

    @Test
    void crucibleRespectsCapacityAndExtractsCleanly() {
        CruciblePool crucible = new CruciblePool(360);
        assertEquals(270, crucible.addMetal(MetalType.IRON, 270));
        assertEquals(90, crucible.freeSpaceMb());
        assertFalse(crucible.canAccept(100));
        assertTrue(crucible.canAccept(90));

        assertEquals(90, crucible.addMetal(MetalType.IRON, 180));
        assertEquals(360, crucible.totalMb());
        assertEquals(3, crucible.visualLevel());

        int scooped = crucible.extract(MetalType.IRON, 200);
        assertEquals(200, scooped);
        assertEquals(160, crucible.totalMb());
        assertEquals(2, crucible.visualLevel());

        assertEquals(160, crucible.extract(MetalType.IRON, 360));
        assertTrue(crucible.isEmpty());
        assertEquals(0, crucible.visualLevel());
    }
}
