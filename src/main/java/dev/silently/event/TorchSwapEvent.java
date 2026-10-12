package dev.silently.event;

import dev.silently.query.NearbyTorches;
import dev.silently.session.TorchSwapSession;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.RedstoneWallTorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class TorchSwapEvent implements AmbientEvent {
    public static final String ID = "torch";
    public static final int RADIUS = 16;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        NearbyTorches.Found found = NearbyTorches.findNearest(level, player.blockPosition(), RADIUS);
        if (found == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.torch.failure", RADIUS));
        }
        BlockState replacement = replacement(found.state());
        if (replacement == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.torch.failure", RADIUS));
        }
        BlockPos pos = found.pos();
        level.setBlock(pos, replacement, Block.UPDATE_ALL);
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.torch.success", pos.getX(), pos.getY(), pos.getZ()),
                new TorchSwapSession(level, player.getUUID(), pos, found.state())
        );
    }

    private static BlockState replacement(BlockState state) {
        if (state.is(Blocks.WALL_TORCH)) {
            return Blocks.REDSTONE_WALL_TORCH.defaultBlockState()
                    .setValue(RedstoneWallTorchBlock.FACING, state.getValue(WallTorchBlock.FACING))
                    .setValue(RedstoneWallTorchBlock.LIT, true);
        }
        if (state.is(Blocks.TORCH)) {
            return Blocks.REDSTONE_TORCH.defaultBlockState().setValue(RedstoneTorchBlock.LIT, true);
        }
        return null;
    }
}
