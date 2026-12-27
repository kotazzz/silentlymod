package dev.silently.paper.query;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Lightable;

import java.util.function.Predicate;

public final class NearbyFurnaces {
    private NearbyFurnaces() {
    }

    public static Location findIdle(World world, Location origin, int radius, Predicate<Location> skip) {
        int radiusSqr = radius * radius;
        int ox = origin.getBlockX();
        int oy = origin.getBlockY();
        int oz = origin.getBlockZ();
        int minY = Math.max(world.getMinHeight(), oy - radius);
        int maxY = Math.min(world.getMaxHeight() - 1, oy + radius);
        Location best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (!world.isChunkLoaded((ox + dx) >> 4, (oz + dz) >> 4)) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    int dy = y - oy;
                    int distance = dx * dx + dy * dy + dz * dz;
                    if (distance == 0 || distance > radiusSqr || distance >= bestDistance) {
                        continue;
                    }
                    Block block = world.getBlockAt(ox + dx, y, oz + dz);
                    if (!isFurnace(block.getType()) || !isIdle(block)) {
                        continue;
                    }
                    Location pos = block.getLocation();
                    if (skip.test(pos)) {
                        continue;
                    }
                    best = pos;
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    private static boolean isFurnace(Material type) {
        return type == Material.FURNACE || type == Material.BLAST_FURNACE || type == Material.SMOKER;
    }

    private static boolean isIdle(Block block) {
        if (!(block.getBlockData() instanceof Lightable lightable) || lightable.isLit()) {
            return false;
        }
        BlockState state = block.getState();
        if (state instanceof org.bukkit.block.Furnace furnace) {
            return furnace.getBurnTime() <= 0 && furnace.getCookTime() <= 0;
        }
        return true;
    }
}