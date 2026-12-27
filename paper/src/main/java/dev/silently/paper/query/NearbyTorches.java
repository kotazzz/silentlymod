package dev.silently.paper.query;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

public final class NearbyTorches {
    public record Found(Location location, BlockData original) {
    }

    private NearbyTorches() {
    }

    public static Found findNearest(Location origin, int radius) {
        World world = origin.getWorld();
        int radiusSqr = radius * radius;
        int ox = origin.getBlockX();
        int oy = origin.getBlockY();
        int oz = origin.getBlockZ();
        int minY = Math.max(world.getMinHeight(), oy - radius);
        int maxY = Math.min(world.getMaxHeight() - 1, oy + radius);
        Location nearestPos = null;
        BlockData nearestState = null;
        int nearestDistance = Integer.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (!world.isChunkLoaded((ox + dx) >> 4, (oz + dz) >> 4)) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    int dy = y - oy;
                    int distance = dx * dx + dy * dy + dz * dz;
                    if (distance > radiusSqr || distance >= nearestDistance) {
                        continue;
                    }
                    Block block = world.getBlockAt(ox + dx, y, oz + dz);
                    Material type = block.getType();
                    if (type != Material.TORCH && type != Material.WALL_TORCH) {
                        continue;
                    }
                    nearestPos = block.getLocation();
                    nearestState = block.getBlockData().clone();
                    nearestDistance = distance;
                }
            }
        }
        if (nearestPos == null) {
            return null;
        }
        return new Found(nearestPos, nearestState);
    }
}