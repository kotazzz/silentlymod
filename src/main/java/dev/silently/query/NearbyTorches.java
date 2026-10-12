package dev.silently.query;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class NearbyTorches {
    private NearbyTorches() {
    }

    public static Found findNearest(ServerLevel level, BlockPos origin, int radius) {
        int radiusSqr = radius * radius;
        BlockPos nearestPos = null;
        BlockState nearestState = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int distance = dx * dx + dy * dy + dz * dz;
                    if (distance > radiusSqr || distance >= nearestDistance) {
                        continue;
                    }
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (!state.is(Blocks.TORCH) && !state.is(Blocks.WALL_TORCH)) {
                        continue;
                    }
                    nearestPos = pos.immutable();
                    nearestState = state;
                    nearestDistance = distance;
                }
            }
        }
        if (nearestPos == null) {
            return null;
        }
        return new Found(nearestPos, nearestState);
    }

    public record Found(BlockPos pos, BlockState state) {
    }
}
