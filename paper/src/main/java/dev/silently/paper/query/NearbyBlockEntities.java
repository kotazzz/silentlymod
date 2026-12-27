package dev.silently.paper.query;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockState;

import java.util.function.Predicate;

public final class NearbyBlockEntities {
    private NearbyBlockEntities() {
    }

    public static <T extends BlockState> T findNearest(
            World world,
            Location origin,
            int radius,
            Class<T> type,
            Predicate<T> test
    ) {
        int minChunkX = (origin.getBlockX() - radius) >> 4;
        int maxChunkX = (origin.getBlockX() + radius) >> 4;
        int minChunkZ = (origin.getBlockZ() - radius) >> 4;
        int maxChunkZ = (origin.getBlockZ() + radius) >> 4;
        double radiusSqr = (double) radius * radius;
        T nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                if (!world.isChunkLoaded(chunkX, chunkZ)) {
                    continue;
                }
                Chunk chunk = world.getChunkAt(chunkX, chunkZ);
                for (BlockState state : chunk.getTileEntities()) {
                    if (!type.isInstance(state)) {
                        continue;
                    }
                    T typed = type.cast(state);
                    Location pos = typed.getLocation();
                    double distance = origin.distanceSquared(pos);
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
