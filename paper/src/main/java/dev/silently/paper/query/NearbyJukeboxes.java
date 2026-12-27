package dev.silently.paper.query;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Jukebox;
import org.bukkit.inventory.ItemStack;

import java.util.function.Predicate;

public final class NearbyJukeboxes {
    private NearbyJukeboxes() {
    }

    public static Location findIdleIndoors(World world, Location origin, int radius, Predicate<Location> skip) {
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
                    if (block.getType() != Material.JUKEBOX || !isIdle(block)) {
                        continue;
                    }
                    Location pos = block.getLocation();
                    if (skip.test(pos) || hasOpenSky(world, pos)) {
                        continue;
                    }
                    best = pos;
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    private static boolean hasOpenSky(World world, Location pos) {
        int x = pos.getBlockX();
        int z = pos.getBlockZ();
        for (int y = pos.getBlockY() + 1; y < world.getMaxHeight(); y++) {
            if (world.getBlockAt(x, y, z).getType().isOccluding()) {
                return false;
            }
        }
        return true;
    }

    private static boolean isIdle(Block block) {
        if (!(block.getState() instanceof Jukebox jukebox)) {
            return false;
        }
        ItemStack record = jukebox.getRecord();
        return (record == null || record.getType().isAir()) && !jukebox.isPlaying();
    }
}