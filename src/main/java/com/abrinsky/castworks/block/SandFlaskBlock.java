package com.abrinsky.castworks.block;

import com.abrinsky.castworks.foundry.FlaskCoolingLogic;
import com.abrinsky.castworks.foundry.MetalType;
import com.abrinsky.castworks.foundry.PatternType;
import com.abrinsky.castworks.item.CastingLadleItem;
import com.abrinsky.castworks.item.LadleContents;
import com.abrinsky.castworks.item.ModItems;
import com.abrinsky.castworks.item.PatternItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Grounded tactile Sand Flask block.
 * Flow: Fill with Green Sand -> Stamp with reusable Pattern -> Pour with Casting Ladle -> Cool -> Shakeout.
 */
public class SandFlaskBlock extends BaseEntityBlock {
    public static final MapCodec<SandFlaskBlock> CODEC = simpleCodec(SandFlaskBlock::new);
    public static final EnumProperty<FlaskStage> STAGE = EnumProperty.create("stage", FlaskStage.class);

    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 6.0, 15.0);

    public SandFlaskBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, FlaskStage.EMPTY));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SandFlaskBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.SAND_FLASK.get(), SandFlaskBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SandFlaskBlockEntity flask)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        // 1. Pack with Green Sand
        if (flask.stage() == FlaskStage.EMPTY && stack.is(ModItems.GREEN_SAND.get())) {
            if (level.isClientSide) {
                return ItemInteractionResult.SUCCESS;
            }
            if (flask.fillWithGreenSand()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7f, 1.0f);
                player.displayClientMessage(Component.literal("Packed Sand Flask with Green Sand. Stamp with a Pattern."), true);
            }
            return ItemInteractionResult.CONSUME;
        }

        // 2. Stamp with reusable Pattern (NOT consumed!)
        if (flask.stage() == FlaskStage.SAND_FILLED && stack.getItem() instanceof PatternItem patternItem) {
            if (level.isClientSide) {
                return ItemInteractionResult.SUCCESS;
            }
            PatternType pattern = patternItem.patternType();
            if (flask.stampPattern(pattern)) {
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7f, 1.1f);
                player.displayClientMessage(Component.literal("Stamped " + pattern.displayName() + " mold (" + pattern.requiredMb() + " mB needed)."), true);
            }
            return ItemInteractionResult.CONSUME;
        }

        // 3. Pour molten metal from Casting Ladle
        if (flask.stage() == FlaskStage.STAMPED && stack.getItem() instanceof CastingLadleItem) {
            if (level.isClientSide) {
                return ItemInteractionResult.SUCCESS;
            }
            LadleContents contents = CastingLadleItem.getContents(stack);
            if (contents.isEmpty()) {
                player.displayClientMessage(Component.literal("Casting Ladle is empty."), true);
                return ItemInteractionResult.CONSUME;
            }
            MetalType metal = contents.metal().orElseThrow();
            PatternType pattern = flask.pattern();
            if (pattern == null || !pattern.supportsMetal(metal)) {
                player.displayClientMessage(Component.literal(metal.displayName() + " cannot be cast in a " + (pattern != null ? pattern.displayName() : "unknown") + " mold."), true);
                return ItemInteractionResult.CONSUME;
            }
            int poured = flask.pourMetal(metal, contents.amountMb());
            if (poured > 0) {
                int remaining = contents.amountMb() - poured;
                CastingLadleItem.setContents(stack, remaining > 0 ? LadleContents.of(metal, remaining) : LadleContents.EMPTY);
                if (flask.stage() == FlaskStage.MOLTEN) {
                    player.displayClientMessage(Component.literal("Poured Molten " + metal.displayName() + "! Cooling..."), true);
                } else {
                    int stillNeeded = Math.max(0, pattern.requiredMb() - flask.pouredMb());
                    player.displayClientMessage(Component.literal("Poured " + poured + " mB (" + stillNeeded + " mB more needed)."), true);
                }
            } else if (flask.metal() != null && flask.metal() != metal) {
                player.displayClientMessage(Component.literal("Flask already contains Molten " + flask.metal().displayName() + "."), true);
            }
            return ItemInteractionResult.CONSUME;
        }

        // 4. Right-click cooled flask to shake out
        if (flask.stage() == FlaskStage.COOLED) {
            if (level.isClientSide) {
                return ItemInteractionResult.SUCCESS;
            }
            List<ItemStack> outputs = flask.shakeOut();
            for (ItemStack out : outputs) {
                if (!player.getInventory().add(out)) {
                    Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, out);
                }
            }
            level.playSound(null, pos, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.7f, 1.05f);
            player.displayClientMessage(Component.literal("Shook out finished casting!"), true);
            return ItemInteractionResult.CONSUME;
        }

        // 5. Inspect status
        if (!level.isClientSide) {
            String msg = switch (flask.stage()) {
                case EMPTY -> "Sand Flask: Empty. Right-click with Green Sand.";
                case SAND_FILLED -> "Sand Flask: Packed with Green Sand. Right-click with a Pattern.";
                case STAMPED -> {
                    PatternType p = flask.pattern();
                    yield "Sand Flask: Stamped (" + (p != null ? p.displayName() : "?") + ", " + flask.pouredMb() + "/" + (p != null ? p.requiredMb() : 0) + " mB).";
                }
                case MOLTEN -> {
                    int pct = (int) Math.round(FlaskCoolingLogic.coolingProgress(flask.coolingTicks(), flask.targetCoolingTicks()) * 100.0);
                    yield "Sand Flask: Cooling (" + pct + "%).";
                }
                case COOLED -> "Sand Flask: Cooled! Right-click to shake out.";
            };
            player.displayClientMessage(Component.literal(msg), true);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof SandFlaskBlockEntity flask) {
            flask.dropContentsOnBreak(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
