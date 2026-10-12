package dev.silently.query;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.function.Predicate;

public final class NearbyFurnaces {
    private NearbyFurnaces() {
    }

    public static AbstractFurnaceBlockEntity findIdle(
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
        AbstractFurnaceBlockEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof AbstractFurnaceBlockEntity furnace)) {
                        continue;
                    }
                    BlockPos pos = furnace.getBlockPos();
                    if (skip.test(pos)) {
                        continue;
                    }
                    double distance = origin.distSqr(pos);
                    if (distance > radiusSqr || distance >= nearestDistance || !isIdle(furnace)) {
                        continue;
                    }
                    nearest = furnace;
                    nearestDistance = distance;
                }
            }
        }
        return nearest;
    }

    private static boolean isIdle(AbstractFurnaceBlockEntity furnace) {
        CompoundTag tag = furnace.saveCustomOnly(furnace.getLevel().registryAccess());
        return tag.getInt("BurnTime") <= 0 && tag.getInt("CookTime") <= 0;
    }
}
