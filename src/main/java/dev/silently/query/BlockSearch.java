package dev.silently.query;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public final class BlockSearch {
    private BlockSearch() {
    }

    public static BlockPos nearest(ServerLevel level, BlockPos origin, int radius, Predicate<BlockState> test) {
        int radiusSqr = radius * radius;
        int minY = Math.max(level.getMinBuildHeight(), origin.getY() - radius);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, origin.getY() + radius);
        BlockPos best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (level.getChunkSource().getChunkNow((origin.getX() + dx) >> 4, (origin.getZ() + dz) >> 4) == null) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    int dy = y - origin.getY();
                    int distance = dx * dx + dy * dy + dz * dz;
                    if (distance == 0 || distance > radiusSqr || distance >= bestDistance) {
                        continue;
                    }
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!test.test(level.getBlockState(pos))) {
                        continue;
                    }
                    best = pos.immutable();
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    public static BlockPos[] nearestPair(
            ServerLevel level,
            BlockPos origin,
            int radius,
            Predicate<BlockState> first,
            Predicate<BlockState> second
    ) {
        int radiusSqr = radius * radius;
        int minY = Math.max(level.getMinBuildHeight(), origin.getY() - radius);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, origin.getY() + radius);
        BlockPos firstPos = null;
        BlockPos secondPos = null;
        int firstDistance = Integer.MAX_VALUE;
        int secondDistance = Integer.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (level.getChunkSource().getChunkNow((origin.getX() + dx) >> 4, (origin.getZ() + dz) >> 4) == null) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    int dy = y - origin.getY();
                    int distance = dx * dx + dy * dy + dz * dz;
                    if (distance == 0 || distance > radiusSqr) {
                        continue;
                    }
                    if (distance >= firstDistance && distance >= secondDistance) {
                        continue;
                    }
                    BlockPos pos = origin.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (distance < firstDistance && first.test(state)) {
                        firstPos = pos.immutable();
                        firstDistance = distance;
                    } else if (distance < secondDistance && second.test(state)) {
                        secondPos = pos.immutable();
                        secondDistance = distance;
                    }
                }
            }
        }
        return new BlockPos[] {firstPos, secondPos};
    }
}
