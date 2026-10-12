package dev.silently.event;

import dev.silently.query.NearbyFurnaces;
import dev.silently.session.FurnaceLitSession;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FurnaceLitEvent implements AmbientEvent {
    public static final String ID = "furnace";
    public static final int RADIUS = 32;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        AbstractFurnaceBlockEntity furnace = NearbyFurnaces.findIdle(
                level,
                player.blockPosition(),
                RADIUS,
                pos -> FurnaceLitSession.isTracked(level, pos)
        );
        if (furnace == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.furnace.failure", RADIUS));
        }
        BlockPos pos = furnace.getBlockPos().immutable();
        BlockState state = furnace.getBlockState();
        if (!(state.getBlock() instanceof AbstractFurnaceBlock)) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.furnace.failure", RADIUS));
        }
        level.setBlock(pos, state.setValue(AbstractFurnaceBlock.LIT, true), Block.UPDATE_ALL);
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.furnace.success", pos.getX(), pos.getY(), pos.getZ()),
                new FurnaceLitSession(level, player.getUUID(), pos)
        );
    }
}
