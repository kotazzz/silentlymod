package dev.silently.query;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.function.Predicate;

public final class NearbyBlockEntities {
    private NearbyBlockEntities() {
    }

    public static <T extends BlockEntity> T findNearest(
            ServerLevel level,
            BlockPos origin,
            int radius,
            Class<T> type,
            Predicate<T> test
    ) {
        int minChunkX = (origin.getX() - radius) >> 4;
        int maxChunkX = (origin.getX() + radius) >> 4;
        int minChunkZ = (origin.getZ() - radius) >> 4;
        int maxChunkZ = (origin.getZ() + radius) >> 4;
        double radiusSqr = (double) radius * radius;
        T nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!type.isInstance(blockEntity)) {
                        continue;
                    }
                    T typed = type.cast(blockEntity);
                    BlockPos pos = typed.getBlockPos();
                    double distance = origin.distSqr(pos);
                    if (distance > radiusSqr || distance >= nearestDistance || !test.test(typed)) {
                        continue;
                    }
                    nearest = typed;
                    nearestDistance = distance;
                }
            }
        }
        return nearest;
    }
}
