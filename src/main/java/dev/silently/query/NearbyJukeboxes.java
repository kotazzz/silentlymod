package dev.silently.query;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.function.Predicate;

public final class NearbyJukeboxes {
    private NearbyJukeboxes() {
    }

    public static JukeboxBlockEntity findIdleIndoors(
            ServerLevel level,
            BlockPos origin,
            int radius,
            Predicate<BlockPos> skip
    ) {
        int minChunkX = (origin.getX() - radius) >> 4;
        int maxChunkX = (origin.getX() + radius) >> 4;
        int minChunkZ = (origin.getZ() - radius) >> 4;
        int maxChunkZ = (origin.getZ() + radius) >> 4;
        double radiusSqr = (double) radius * radius;
        JukeboxBlockEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof JukeboxBlockEntity jukebox)) {
                        continue;
                    }
                    BlockPos pos = jukebox.getBlockPos();
                    double distance = origin.distSqr(pos);
                    if (distance > radiusSqr
                            || distance >= nearestDistance
                            || skip.test(pos)
                            || !jukebox.getTheItem().isEmpty()
                            || level.canSeeSky(pos.above())) {
                        continue;
                    }
                    nearest = jukebox;
                    nearestDistance = distance;
                }
            }
        }
        return nearest;
    }
}
