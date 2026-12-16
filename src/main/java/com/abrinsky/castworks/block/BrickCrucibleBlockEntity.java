package com.abrinsky.castworks.block;

import com.abrinsky.castworks.CastworksConfig;
import com.abrinsky.castworks.foundry.CruciblePool;
import com.abrinsky.castworks.foundry.MeltingRegistry;
import com.abrinsky.castworks.foundry.MetalType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * BlockEntity for the Tier 1 Brick Crucible.
 * Melts ores, ingots, nuggets, and scrap or mob-farm gear over a heat source,
 * alloys compatible molten metals automatically, and supports hopper/chute input.
 */
public class BrickCrucibleBlockEntity extends BlockEntity {
    public static final int INPUT_SLOTS = 4;
    public static final int BASE_MELT_TICKS = 60; // 3 seconds at 1.0x heat

    private final CruciblePool pool = new CruciblePool(CruciblePool.DEFAULT_CAPACITY_MB);
    private int meltProgressTicks = 0;
    private int activeMeltSlot = -1;
    private ItemStack activeMeltItem = ItemStack.EMPTY;

    private final ItemStackHandler inputInventory = new ItemStackHandler(INPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            if (slot == activeMeltSlot) {
                ItemStack current = getStackInSlot(slot);
                if (current.isEmpty() || !ItemStack.isSameItemSameComponents(current, activeMeltItem)) {
                    meltProgressTicks = 0;
                    activeMeltSlot = -1;
                    activeMeltItem = ItemStack.EMPTY;
                }
            }
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return canEverMeltInCrucible(stack);
        }
    };

    /**
     * Insert-only capability wrapper so hoppers or pipes below cannot pull unmelted items out.
     */
    private final IItemHandler insertOnlyHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return inputInventory.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inputInventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return inputInventory.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inputInventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return inputInventory.isItemValid(slot, stack);
        }
    };

    public BrickCrucibleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BRICK_CRUCIBLE.get(), pos, state);
    }

    public CruciblePool pool() {
        return pool;
    }

    public IItemHandler itemHandler() {
        return insertOnlyHandler;
    }

    public boolean canEverMeltInCrucible(ItemStack stack) {
        return MeltingRegistry.resolve(stack)
                .map(res -> res.amountMb() > 0 && res.amountMb() <= pool.capacityMb())
                .orElse(false);
    }

    public int getMeltProgressTicks() {
        return meltProgressTicks;
    }

    public int countQueuedItems() {
        int count = 0;
        for (int i = 0; i < inputInventory.getSlots(); i++) {
            count += inputInventory.getStackInSlot(i).getCount();
        }
        return count;
    }

    /**
     * Inserts a single item from player interaction if meltable.
     */
    public boolean insertOneItem(ItemStack held) {
        if (!canEverMeltInCrucible(held)) {
            return false;
        }
        ItemStack single = held.copyWithCount(1);
        for (int i = 0; i < inputInventory.getSlots(); i++) {
            ItemStack remainder = inputInventory.insertItem(i, single, false);
            if (remainder.isEmpty()) {
                setChanged();
                return true;
            }
        }
        return false;
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < inputInventory.getSlots(); i++) {
            ItemStack stack = inputInventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
                inputInventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BrickCrucibleBlockEntity be) {
        HeatSourceHelper.HeatInfo heat = HeatSourceHelper.inspectHeatBelow(level, pos);
        boolean activelyMelting = false;

        if (heat.isHeated()) {
            int activeSlot = be.findNextMeltableSlot();
            if (activeSlot >= 0) {
                ItemStack slotStack = be.inputInventory.getStackInSlot(activeSlot);
                Optional<MeltingRegistry.MeltResult> resolved = MeltingRegistry.resolve(slotStack);
                if (resolved.isPresent() && be.pool.canAccept(resolved.get().amountMb())) {
                    if (be.activeMeltSlot != activeSlot || !ItemStack.isSameItemSameComponents(be.activeMeltItem, slotStack)) {
                        be.meltProgressTicks = 0;
                        be.activeMeltSlot = activeSlot;
                        be.activeMeltItem = slotStack.copyWithCount(1);
                    }
                    activelyMelting = true;
                    be.meltProgressTicks++;
                    be.setChanged();
                    int targetTicks = CastworksConfig.computeEffectiveMeltingTicks(
                            BASE_MELT_TICKS,
                            heat.speedMultiplier(),
                            CastworksConfig.getMeltingSpeedMultiplier()
                    );
                    if (be.meltProgressTicks >= targetTicks) {
                        be.meltProgressTicks = 0;
                        be.activeMeltSlot = -1;
                        be.activeMeltItem = ItemStack.EMPTY;
                        MeltingRegistry.MeltResult result = resolved.get();
                        be.inputInventory.extractItem(activeSlot, 1, false);
                        be.pool.addMetal(result.metal(), result.amountMb());
                        level.playSound(null, pos, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.45f, 0.9f + level.random.nextFloat() * 0.25f);
                        be.syncToClient();
                    }
                } else {
                    be.resetMeltProgress();
                }
            } else {
                be.resetMeltProgress();
            }
        } else {
            be.resetMeltProgress();
        }

        // Subtle heat and smoke particles when melting or holding molten metal over heat
        if (level instanceof ServerLevel serverLevel && (activelyMelting || (heat.isHeated() && !be.pool.isEmpty()))) {
            if (level.getGameTime() % 12 == 0) {
                double px = pos.getX() + 0.35 + level.random.nextDouble() * 0.3;
                double py = pos.getY() + 0.85;
                double pz = pos.getZ() + 0.35 + level.random.nextDouble() * 0.3;
                serverLevel.sendParticles(ParticleTypes.SMOKE, px, py, pz, 1, 0.02, 0.04, 0.02, 0.01);
                if (activelyMelting) {
                    serverLevel.sendParticles(ParticleTypes.FLAME, px, py, pz, 1, 0.03, 0.02, 0.03, 0.005);
                }
            }
        }

        // Sync visual blockstate properties if changed
        boolean shouldBeLit = heat.isHeated() && (activelyMelting || !be.pool.isEmpty());
        int visualLevel = be.pool.visualLevel();
        if (state.getValue(BrickCrucibleBlock.LIT) != shouldBeLit
                || state.getValue(BrickCrucibleBlock.MOLTEN_LEVEL) != visualLevel) {
            BlockState updated = state
                    .setValue(BrickCrucibleBlock.LIT, shouldBeLit)
                    .setValue(BrickCrucibleBlock.MOLTEN_LEVEL, visualLevel);
            level.setBlock(pos, updated, Block.UPDATE_ALL);
        }
    }

    private void resetMeltProgress() {
        if (meltProgressTicks != 0 || activeMeltSlot != -1 || !activeMeltItem.isEmpty()) {
            meltProgressTicks = 0;
            activeMeltSlot = -1;
            activeMeltItem = ItemStack.EMPTY;
            setChanged();
        }
    }

    /**
     * Picks the first queued slot whose resolved melt yield fits in remaining crucible space,
     * preventing larger items from head-of-line blocking smaller items.
     */
    private int findNextMeltableSlot() {
        for (int i = 0; i < inputInventory.getSlots(); i++) {
            ItemStack stack = inputInventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Optional<MeltingRegistry.MeltResult> res = MeltingRegistry.resolve(stack);
                if (res.isPresent() && pool.canAccept(res.get().amountMb())) {
                    return i;
                }
            }
        }
        return -1;
    }

    public void syncToClient() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inputInventory.serializeNBT(registries));
        tag.putInt("MeltProgress", meltProgressTicks);

        CompoundTag poolTag = new CompoundTag();
        for (Map.Entry<MetalType, Integer> entry : pool.snapshot().entrySet()) {
            poolTag.putInt(entry.getKey().id(), entry.getValue());
        }
        tag.put("MoltenPool", poolTag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Items")) {
            inputInventory.deserializeNBT(registries, tag.getCompound("Items"));
        }
        meltProgressTicks = tag.getInt("MeltProgress");

        Map<MetalType, Integer> loaded = new EnumMap<>(MetalType.class);
        if (tag.contains("MoltenPool")) {
            CompoundTag poolTag = tag.getCompound("MoltenPool");
            for (String key : poolTag.getAllKeys()) {
                MetalType.byId(key).ifPresent(metal -> {
                    int amt = poolTag.getInt(key);
                    if (amt > 0) {
                        loaded.put(metal, amt);
                    }
                });
            }
        }
        pool.loadRaw(loaded);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
