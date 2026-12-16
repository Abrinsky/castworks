package com.abrinsky.castworks.block;

import com.abrinsky.castworks.foundry.MeltingRegistry;
import com.abrinsky.castworks.foundry.MetalType;
import com.abrinsky.castworks.item.CastingLadleItem;
import com.abrinsky.castworks.item.LadleContents;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

/**
 * Tier 1 Brick Crucible block.
 * Place above a heat source to melt ingots, raw ores, and scrap gear, then scoop molten metal with a Casting Ladle.
 */
public class BrickCrucibleBlock extends BaseEntityBlock {
    public static final MapCodec<BrickCrucibleBlock> CODEC = simpleCodec(BrickCrucibleBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final IntegerProperty MOLTEN_LEVEL = IntegerProperty.create("molten_level", 0, 3);

    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);

    public BrickCrucibleBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(LIT, false)
                .setValue(MOLTEN_LEVEL, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, MOLTEN_LEVEL);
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
        return new BrickCrucibleBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.BRICK_CRUCIBLE.get(), BrickCrucibleBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof BrickCrucibleBlockEntity crucible)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        // 1. Casting Ladle interaction (scoop or pour back)
        if (stack.getItem() instanceof CastingLadleItem) {
            if (level.isClientSide) {
                return ItemInteractionResult.SUCCESS;
            }
            LadleContents contents = CastingLadleItem.getContents(stack);
            if (player.isShiftKeyDown() && !contents.isEmpty()) {
                // Pour metal back into crucible
                MetalType metal = contents.metal().orElseThrow();
                int accepted = crucible.pool().addMetal(metal, contents.amountMb());
                if (accepted > 0) {
                    int remaining = contents.amountMb() - accepted;
                    CastingLadleItem.setContents(stack, remaining > 0 ? LadleContents.of(metal, remaining) : LadleContents.EMPTY);
                    crucible.syncToClient();
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 0.7f, 1.0f);
                    player.displayClientMessage(Component.literal("Returned " + MetalType.formatAmount(accepted) + " of " + metal.displayName() + " to crucible."), true);
                } else {
                    player.displayClientMessage(Component.literal("Crucible is full."), true);
                }
                return ItemInteractionResult.CONSUME;
            }

            // Scoop molten metal out of crucible
            MetalType targetMetal;
            int spaceInLadle;
            if (contents.isEmpty()) {
                Optional<MetalType> dom = crucible.pool().dominantMetal();
                if (dom.isEmpty()) {
                    player.displayClientMessage(Component.literal("Crucible has no molten metal to scoop."), true);
                    return ItemInteractionResult.CONSUME;
                }
                targetMetal = dom.get();
                spaceInLadle = CastingLadleItem.CAPACITY_MB;
            } else {
                targetMetal = contents.metal().orElseThrow();
                spaceInLadle = Math.max(0, CastingLadleItem.CAPACITY_MB - contents.amountMb());
            }

            if (spaceInLadle <= 0) {
                player.displayClientMessage(Component.literal("Casting Ladle is already full."), true);
                return ItemInteractionResult.CONSUME;
            }

            int scooped = crucible.pool().extract(targetMetal, spaceInLadle);
            if (scooped > 0) {
                int newAmount = (contents.isEmpty() ? 0 : contents.amountMb()) + scooped;
                CastingLadleItem.setContents(stack, LadleContents.of(targetMetal, newAmount));
                crucible.syncToClient();
                level.playSound(null, pos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 0.75f, 1.0f);
                player.displayClientMessage(Component.literal("Scooped " + MetalType.formatAmount(scooped) + " of Molten " + targetMetal.displayName() + "."), true);
            } else {
                player.displayClientMessage(Component.literal("No Molten " + targetMetal.displayName() + " in crucible."), true);
            }
            return ItemInteractionResult.CONSUME;
        }

        // 2. Meltable item insertion
        if (!stack.isEmpty() && MeltingRegistry.isMeltable(stack)) {
            if (level.isClientSide) {
                return ItemInteractionResult.SUCCESS;
            }
            if (crucible.insertOneItem(stack)) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.5f, 1.2f);
                return ItemInteractionResult.CONSUME;
            }
            player.displayClientMessage(Component.literal("Crucible input slots are full."), true);
            return ItemInteractionResult.CONSUME;
        }

        // 3. Empty hand or non-meltable: inspect crucible status
        if (!level.isClientSide) {
            HeatSourceHelper.HeatInfo heat = HeatSourceHelper.inspectHeatBelow(level, pos);
            StringBuilder msg = new StringBuilder("Brick Crucible [").append(heat.label()).append("]");
            if (crucible.pool().isEmpty()) {
                msg.append(" | Empty");
            } else {
                msg.append(" | ");
                boolean first = true;
                for (Map.Entry<MetalType, Integer> entry : crucible.pool().snapshot().entrySet()) {
                    if (!first) {
                        msg.append(", ");
                    }
                    msg.append(entry.getKey().displayName()).append(": ").append(MetalType.formatAmount(entry.getValue()));
                    first = false;
                }
            }
            int queued = crucible.countQueuedItems();
            if (queued > 0) {
                msg.append(" | Queued: ").append(queued);
            }
            player.displayClientMessage(Component.literal(msg.toString()), true);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof BrickCrucibleBlockEntity crucible) {
            crucible.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
