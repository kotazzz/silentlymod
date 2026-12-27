package dev.silently.paper.query;

import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.Location;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;

import java.util.Random;

public final class NearbySigns {
    private NearbySigns() {
    }

    public static Sign findWithText(Player player, int radius, Random random) {
        World world = player.getWorld();
        int originX = player.getLocation().getBlockX();
        int originY = player.getLocation().getBlockY();
        int originZ = player.getLocation().getBlockZ();
        int minChunkX = (originX - radius) >> 4;
        int maxChunkX = (originX + radius) >> 4;
        int minChunkZ = (originZ - radius) >> 4;
        int maxChunkZ = (originZ + radius) >> 4;
        int centerChunkX = originX >> 4;
        int centerChunkZ = originZ >> 4;
        int maxRing = Math.max(
                Math.max(centerChunkX - minChunkX, maxChunkX - centerChunkX),
                Math.max(centerChunkZ - minChunkZ, maxChunkZ - centerChunkZ)
        );
        double radiusSqr = (double) radius * radius;
        Location origin = new Location(world, originX + 0.5, originY + 0.5, originZ + 0.5);

        for (int ring = 0; ring <= maxRing; ring++) {
            Sign chosen = null;
            int seen = 0;
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) {
                        continue;
                    }
                    int chunkX = centerChunkX + dx;
                    int chunkZ = centerChunkZ + dz;
                    if (chunkX < minChunkX || chunkX > maxChunkX || chunkZ < minChunkZ || chunkZ > maxChunkZ) {
                        continue;
                    }
                    if (!world.isChunkLoaded(chunkX, chunkZ)) {
                        continue;
                    }
                    Chunk chunk = world.getChunkAt(chunkX, chunkZ);
                    for (BlockState state : chunk.getTileEntities()) {
                        if (!(state instanceof Sign sign)) {
                            continue;
                        }
                        double distance = sign.getLocation().distanceSquared(origin);
                        if (distance > radiusSqr) {
                            continue;
                        }
                        if (!SignTexts.hasText(sign, Side.FRONT)) {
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