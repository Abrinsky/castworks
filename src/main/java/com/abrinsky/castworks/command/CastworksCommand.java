package com.abrinsky.castworks.command;

import com.abrinsky.castworks.block.BrickCrucibleBlockEntity;
import com.abrinsky.castworks.block.HeatSourceHelper;
import com.abrinsky.castworks.block.SandFlaskBlockEntity;
import com.abrinsky.castworks.foundry.FlaskCoolingLogic;
import com.abrinsky.castworks.foundry.MetalType;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Map;

/**
 * Provides /castworks info to inspect a Brick Crucible or Sand Flask at crosshair or nearby.
 */
public final class CastworksCommand {
    private CastworksCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("castworks")
                .then(Commands.literal("info")
                        .executes(ctx -> executeInfo(ctx.getSource()))));
    }

    private static int executeInfo(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("This command must be run by a player."));
            return 0;
        }

        Level level = player.level();
        BlockEntity target = null;

        // 1. Check block at crosshair up to 6 blocks
        HitResult hit = player.pick(6.0, 0.0f, false);
        if (hit instanceof BlockHitResult blockHit) {
            BlockPos hitPos = blockHit.getBlockPos();
            if (level.isLoaded(hitPos)) {
                BlockEntity be = level.getBlockEntity(hitPos);
                if (be instanceof BrickCrucibleBlockEntity || be instanceof SandFlaskBlockEntity) {
                    target = be;
                }
            }
        }

        // 2. Fallback: nearest Brick Crucible or Sand Flask within 5 blocks
        if (target == null) {
            BlockPos origin = player.blockPosition();
            double bestDistSq = Double.MAX_VALUE;
            for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-5, -3, -5), origin.offset(5, 3, 5))) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof BrickCrucibleBlockEntity || be instanceof SandFlaskBlockEntity) {
                    double distSq = pos.distSqr(origin);
                    if (distSq < bestDistSq) {
                        bestDistSq = distSq;
                        target = be;
                    }
                }
            }
        }

        if (target == null) {
            source.sendSuccess(() -> Component.literal("No Brick Crucible or Sand Flask found at crosshair or within 5 blocks."), false);
            return 0;
        }

        if (target instanceof BrickCrucibleBlockEntity crucible) {
            BlockPos pos = crucible.getBlockPos();
            HeatSourceHelper.HeatInfo heat = HeatSourceHelper.inspectHeatBelow(level, pos);
            StringBuilder sb = new StringBuilder();
            sb.append("Brick Crucible at ").append(pos.toShortString())
                    .append("\nHeat: ").append(heat.label())
                    .append("\nCapacity: ").append(crucible.pool().totalMb()).append(" / ").append(crucible.pool().capacityMb()).append(" mB")
                    .append("\nQueued items: ").append(crucible.countQueuedItems());
            if (!crucible.pool().isEmpty()) {
                sb.append("\nMolten Metals:");
                for (Map.Entry<MetalType, Integer> entry : crucible.pool().snapshot().entrySet()) {
                    sb.append("\n - ").append(entry.getKey().displayName()).append(": ").append(MetalType.formatAmount(entry.getValue()));
                }
            }
            String report = sb.toString();
            source.sendSuccess(() -> Component.literal(report), false);
            return 1;
        }

        if (target instanceof SandFlaskBlockEntity flask) {
            BlockPos pos = flask.getBlockPos();
            boolean cold = HeatSourceHelper.hasColdNeighbor(level, pos);
            StringBuilder sb = new StringBuilder();
            sb.append("Sand Flask at ").append(pos.toShortString())
                    .append("\nStage: ").append(flask.stage().getSerializedName())
                    .append("\nPattern: ").append(flask.pattern() != null ? flask.pattern().displayName() : "None")
                    .append("\nMetal: ").append(flask.metal() != null ? flask.metal().displayName() : "None")
                    .append("\nPoured: ").append(flask.pouredMb()).append(" mB");
            if (flask.pattern() != null) {
                sb.append(" / ").append(flask.pattern().requiredMb()).append(" mB");
            }
            if (flask.stage() == com.abrinsky.castworks.block.FlaskStage.MOLTEN) {
                int pct = (int) Math.round(FlaskCoolingLogic.coolingProgress(flask.coolingTicks(), flask.targetCoolingTicks()) * 100.0);
                sb.append("\nCooling: ").append(pct).append("% (").append(cold ? "Fast cooling" : "Ambient").append(")");
            }
            String report = sb.toString();
            source.sendSuccess(() -> Component.literal(report), false);
            return 1;
        }

        return 0;
    }
}
