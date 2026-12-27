package dev.silently.paper.query;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import java.util.function.Predicate;

public final class BlockSearch {
    private BlockSearch() {
    }

    public static Location nearest(World world, Location origin, int radius, Predicate<Block> test) {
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
                    if (!test.test(block)) {
                        continue;
                    }
                    best = block.getLocation();
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    public static Location[] nearestPair(
            World world,
            Location origin,
            int radius,
            Predicate<Block> first,
            Predicate<Block> second
    ) {
        int radiusSqr = radius * radius;
        int ox = origin.getBlockX();
        int oy = origin.getBlockY();
        int oz = origin.getBlockZ();
        int minY = Math.max(world.getMinHeight(), oy - radius);
        int maxY = Math.min(world.getMaxHeight() - 1, oy + radius);
        Location firstPos = null;
        Location secondPos = null;
        int firstDistance = Integer.MAX_VALUE;
        int secondDistance = Integer.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (!world.isChunkLoaded((ox + dx) >> 4, (oz + dz) >> 4)) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    int dy = y - oy;
                    int distance = dx * dx + dy * dy + dz * dz;
                    if (distance == 0 || distance > radiusSqr) {
                        continue;
                    }
                    if (distance >= firstDistance && distance >= secondDistance) {
                        continue;
                    }
                    Block block = world.getBlockAt(ox + dx, y, oz + dz);
                    if (distance < firstDistance && first.test(block)) {
                        firstPos = block.getLocation();
                        firstDistance = distance;
                    } else if (distance < secondDistance && second.test(block)) {
                        secondPos = block.getLocation();
                        secondDistance = distance;
                    }
                }
            }
        }
        return new Location[] {firstPos, secondPos};
    }
}