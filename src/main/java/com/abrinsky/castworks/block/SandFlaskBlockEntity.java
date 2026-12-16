package com.abrinsky.castworks.block;

import com.abrinsky.castworks.CastworksConfig;
import com.abrinsky.castworks.foundry.CastingOutputRegistry;
import com.abrinsky.castworks.foundry.FlaskCoolingLogic;
import com.abrinsky.castworks.foundry.MetalType;
import com.abrinsky.castworks.foundry.PatternType;
import com.abrinsky.castworks.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * BlockEntity for the tactile Sand Flask.
 * Tracks Green Sand packing, stamped Pattern, poured molten Metal, cooling progress,
 * and automatic or manual shakeout.
 */
public class SandFlaskBlockEntity extends BlockEntity {
    private FlaskStage stage = FlaskStage.EMPTY;
    @Nullable
    private PatternType pattern = null;
    @Nullable
    private MetalType metal = null;
    private int pouredMb = 0;
    private int coolingTicks = 0;
    private int targetCoolingTicks = FlaskCoolingLogic.DEFAULT_BASE_COOLING_TICKS;

    public SandFlaskBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SAND_FLASK.get(), pos, state);
    }

    public FlaskStage stage() {
        return stage;
    }

    public @Nullable PatternType pattern() {
        return pattern;
    }

    public @Nullable MetalType metal() {
        return metal;
    }

    public int pouredMb() {
        return pouredMb;
    }

    public int coolingTicks() {
        return coolingTicks;
    }

    public int targetCoolingTicks() {
        return targetCoolingTicks;
    }

    public boolean fillWithGreenSand() {
        if (stage != FlaskStage.EMPTY) {
            return false;
        }
        stage = FlaskStage.SAND_FILLED;
        pattern = null;
        metal = null;
        pouredMb = 0;
        coolingTicks = 0;
        updateBlockState();
        return true;
    }

    public boolean stampPattern(PatternType patternType) {
        if (stage != FlaskStage.SAND_FILLED || patternType == null) {
            return false;
        }
        this.pattern = patternType;
        this.stage = FlaskStage.STAMPED;
        this.metal = null;
        this.pouredMb = 0;
        updateBlockState();
        return true;
    }

    /**
     * Pours molten metal into a stamped flask. Supports single-scoop or multi-scoop pours.
     *
     * @return amount of mB actually consumed from the ladle, or 0 if incompatible
     */
    public int pourMetal(MetalType incomingMetal, int availableMb) {
        if (stage != FlaskStage.STAMPED || pattern == null || incomingMetal == null || availableMb <= 0) {
            return 0;
        }
        if (!pattern.supportsMetal(incomingMetal)) {
            return 0;
        }
        if (this.metal != null && this.metal != incomingMetal) {
            return 0;
        }

        int needed = Math.max(0, pattern.requiredMb() - pouredMb);
        if (needed <= 0) {
            return 0;
        }

        int accepted = Math.min(needed, availableMb);
        this.metal = incomingMetal;
        this.pouredMb += accepted;

        if (this.pouredMb >= pattern.requiredMb()) {
            this.stage = FlaskStage.MOLTEN;
            this.coolingTicks = 0;
            boolean cold = level != null && HeatSourceHelper.hasColdNeighbor(level, worldPosition);
            this.targetCoolingTicks = FlaskCoolingLogic.computeCoolingDuration(
                    cold,
                    CastworksConfig.getBaseCoolingTicks(),
                    CastworksConfig.getFastCoolingTicks()
            );
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.LAVA,
                        worldPosition.getX() + 0.5,
                        worldPosition.getY() + 0.45,
                        worldPosition.getZ() + 0.5,
                        6, 0.15, 0.08, 0.15, 0.02
                );
                serverLevel.sendParticles(
                        ParticleTypes.SMOKE,
                        worldPosition.getX() + 0.5,
                        worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5,
                        8, 0.12, 0.08, 0.12, 0.02
                );
            }
            if (level != null) {
                level.playSound(null, worldPosition, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.15f);
            }
        }
        updateBlockState();
        return accepted;
    }

    /**
     * Shakes out a cooled flask, returning the cast output, automatic sprue scrap nuggets,
     * and ~90% of the Green Sand, then resetting the flask to EMPTY.
     */
    public List<ItemStack> shakeOut() {
        return collectShakeOutDropsAndReset(true);
    }

    private List<ItemStack> collectShakeOutDropsAndReset(boolean updateWorld) {
        List<ItemStack> drops = new ArrayList<>();
        if (stage != FlaskStage.COOLED || pattern == null || metal == null) {
            return drops;
        }

        ItemStack castItem = CastingOutputRegistry.createCastOutput(pattern, metal);
        if (!castItem.isEmpty()) {
            drops.add(castItem);
        }

        int excessMb = Math.max(0, pouredMb - pattern.requiredMb());
        int sprueNuggets = FlaskCoolingLogic.computeSprueNuggets(pattern, excessMb);
        if (sprueNuggets > 0) {
            ItemStack nuggets = CastingOutputRegistry.createNugget(metal, sprueNuggets);
            if (!nuggets.isEmpty()) {
                drops.add(nuggets);
            }
        }

        double roll = level != null ? level.random.nextDouble() : 0.0;
        if (FlaskCoolingLogic.shouldReturnGreenSand(roll, CastworksConfig.getGreenSandReturnChance())) {
            drops.add(new ItemStack(ModItems.GREEN_SAND.get()));
        }

        // Reset flask cleanly
        this.stage = FlaskStage.EMPTY;
        this.pattern = null;
        this.metal = null;
        this.pouredMb = 0;
        this.coolingTicks = 0;
        if (updateWorld) {
            updateBlockState();
        } else {
            setChanged();
        }
        return drops;
    }

    /**
     * Drops any packed Green Sand, solidified scrap nuggets, or finished casting
     * when the Sand Flask block is broken so items are never silently deleted.
     */
    public void dropContentsOnBreak(Level level, BlockPos pos) {
        if (stage == FlaskStage.EMPTY) {
            return;
        }
        List<ItemStack> drops = new ArrayList<>();
        if (stage == FlaskStage.COOLED) {
            drops.addAll(collectShakeOutDropsAndReset(false));
        } else {
            drops.add(new ItemStack(ModItems.GREEN_SAND.get()));
            if (metal != null && pouredMb >= MetalType.NUGGET_MB) {
                int nuggets = pouredMb / MetalType.NUGGET_MB;
                ItemStack scrap = CastingOutputRegistry.createNugget(metal, nuggets);
                if (!scrap.isEmpty()) {
                    drops.add(scrap);
                }
            }
            this.stage = FlaskStage.EMPTY;
            this.pattern = null;
            this.metal = null;
            this.pouredMb = 0;
            this.coolingTicks = 0;
            setChanged();
        }
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, drop);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SandFlaskBlockEntity be) {
        if (be.stage == FlaskStage.MOLTEN) {
            boolean cold = HeatSourceHelper.hasColdNeighbor(level, pos);
            be.targetCoolingTicks = FlaskCoolingLogic.computeCoolingDuration(
                    cold,
                    CastworksConfig.getBaseCoolingTicks(),
                    CastworksConfig.getFastCoolingTicks()
            );
            be.coolingTicks++;
            be.setChanged();

            if (level instanceof ServerLevel serverLevel && level.getGameTime() % 10 == 0) {
                serverLevel.sendParticles(
                        cold ? ParticleTypes.CLOUD : ParticleTypes.SMOKE,
                        pos.getX() + 0.5,
                        pos.getY() + 0.45,
                        pos.getZ() + 0.5,
                        1, 0.1, 0.05, 0.1, 0.01
                );
            }

            if (FlaskCoolingLogic.isCooled(be.coolingTicks, be.targetCoolingTicks)) {
                be.stage = FlaskStage.COOLED;
                be.updateBlockState();
                level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.5f, 1.35f);
            }
        } else if (be.stage == FlaskStage.COOLED) {
            // Automatic shakeout when sitting on top of a Shakeout Grate
            BlockPos gratePos = pos.below();
            if (level.isInWorldBounds(gratePos) && level.isLoaded(gratePos)
                    && level.getBlockState(gratePos).is(ModBlocks.SHAKEOUT_GRATE.get())) {
                List<ItemStack> outputs = be.shakeOut();
                if (!outputs.isEmpty()) {
                    BlockPos belowGrate = pos.below(2);
                    IItemHandler belowHandler = (level.isInWorldBounds(belowGrate) && level.isLoaded(belowGrate))
                            ? level.getCapability(Capabilities.ItemHandler.BLOCK, belowGrate, Direction.UP)
                            : null;
                    for (ItemStack out : outputs) {
                        ItemStack rem = belowHandler != null
                                ? ItemHandlerHelper.insertItemStacked(belowHandler, out, false)
                                : out;
                        if (!rem.isEmpty()) {
                            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() - 0.5, pos.getZ() + 0.5, rem);
                        }
                    }
                    level.playSound(null, pos, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.7f, 1.0f);
                }
            }
        }
    }

    private void updateBlockState() {
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState current = getBlockState();
            if (current.hasProperty(SandFlaskBlock.STAGE) && current.getValue(SandFlaskBlock.STAGE) != stage) {
                level.setBlock(worldPosition, current.setValue(SandFlaskBlock.STAGE, stage), Block.UPDATE_ALL);
            } else {
                level.sendBlockUpdated(worldPosition, current, current, Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("Stage", stage.getSerializedName());
        if (pattern != null) {
            tag.putString("Pattern", pattern.id());
        }
        if (metal != null) {
            tag.putString("Metal", metal.id());
        }
        tag.putInt("PouredMb", pouredMb);
        tag.putInt("CoolingTicks", coolingTicks);
        tag.putInt("TargetCoolingTicks", targetCoolingTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        String stageName = tag.getString("Stage");
        stage = FlaskStage.EMPTY;
        for (FlaskStage candidate : FlaskStage.values()) {
            if (candidate.getSerializedName().equals(stageName)) {
                stage = candidate;
                break;
            }
        }
        pattern = PatternType.byId(tag.getString("Pattern")).orElse(null);
        metal = MetalType.byId(tag.getString("Metal")).orElse(null);
        pouredMb = tag.getInt("PouredMb");
        coolingTicks = tag.getInt("CoolingTicks");
        targetCoolingTicks = Math.max(10, tag.getInt("TargetCoolingTicks"));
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
