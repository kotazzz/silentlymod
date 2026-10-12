package dev.silently.query;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

public final class NearbySigns {
    private NearbySigns() {
    }

    @Nullable
    public static SignBlockEntity findWithText(ServerLevel level, BlockPos origin, int radius, RandomSource random) {
        int minChunkX = (origin.getX() - radius) >> 4;
        int maxChunkX = (origin.getX() + radius) >> 4;
        int minChunkZ = (origin.getZ() - radius) >> 4;
        int maxChunkZ = (origin.getZ() + radius) >> 4;
        int centerX = origin.getX() >> 4;
        int centerZ = origin.getZ() >> 4;
        int maxRing = Math.max(
                Math.max(centerX - minChunkX, maxChunkX - centerX),
                Math.max(centerZ - minChunkZ, maxChunkZ - centerZ)
        );
        double radiusSqr = (double) radius * radius;

        for (int ring = 0; ring <= maxRing; ring++) {
            SignBlockEntity chosen = null;
            int seen = 0;
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) {
                        continue;
                    }
                    int chunkX = centerX + dx;
                    int chunkZ = centerZ + dz;
                    if (chunkX < minChunkX || chunkX > maxChunkX || chunkZ < minChunkZ || chunkZ > maxChunkZ) {
                        continue;
                    }
                    LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                    if (chunk == null) {
                        continue;
                    }
                    for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                        if (!(blockEntity instanceof SignBlockEntity sign)) {
                            continue;
                        }
                        if (origin.distSqr(sign.getBlockPos()) > radiusSqr) {
                            continue;
                        }
                        if (!SignTexts.hasText(sign)) {
                            continue;
                        }
                        seen++;
                        if (random.nextInt(seen) == 0) {
                            chosen = sign;
                        }
                    }
                }
            }
            if (chosen != null) {
                return chosen;
            }
        }
        return null;
    }
}
