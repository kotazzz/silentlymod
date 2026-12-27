package dev.silently.paper.query;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Light;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.concurrent.ThreadLocalRandom;

public final class LightSpots {
    private LightSpots() {
    }

    public static int randomGhostLevel() {
        return 1 + ThreadLocalRandom.current().nextInt(4);
    }

    public static Location placeBehindLook(Player player, int light) {
        Vector eye = player.getEyeLocation().toVector();
        Vector look = player.getEyeLocation().getDirection().normalize();
        World world = player.getWorld();
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
            double distance = 4.0 + ThreadLocalRandom.current().nextDouble() * 6.0;
            Vector point = new Vector(
                    player.getX() + Math.cos(angle) * distance,
                    player.getY() + ThreadLocalRandom.current().nextInt(3) - 1,
                    player.getZ() + Math.sin(angle) * distance
            );
            Vector toward = point.clone().subtract(eye).normalize();
            if (toward.dot(look) > 0.35) {
                continue;
            }
            Location placed = place(world, point.getBlockX(), point.getBlockY(), point.getBlockZ(), light);
            if (placed != null) {
                return placed;
            }
        }
        return null;
    }

    public static Location placeNearby(Player player, int light, double minDistance, double maxDistance) {
        World world = player.getWorld();
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
            double distance = minDistance + ThreadLocalRandom.current().nextDouble() * Math.max(0.1, maxDistance - minDistance);
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
            int y = player.getLocation().getBlockY() + ThreadLocalRandom.current().nextInt(3) - 1;
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
            Location placed = place(world, x, y, z, light);
            if (placed != null) {
                return placed;
            }
        }
        return null;
    }

    public static Location place(World world, int x, int y, int z, int light) {
        if (!world.isChunkLoaded(x >> 4, z >> 4)) {
            return null;
        }
        Block block = world.getBlockAt(x, y, z);
        if (!block.getType().isAir()) {
            return null;
        }
        Light data = (Light) Bukkit.createBlockData(Material.LIGHT);
        data.setLevel(light);
        block.setBlockData(data);
        return block.getLocation();
    }

    public static void remove(World world, Location pos, int light) {
        int chunkX = pos.getBlockX() >> 4;
        int chunkZ = pos.getBlockZ() >> 4;
        if (!world.isChunkLoaded(chunkX, chunkZ)) {
            world.loadChunk(chunkX, chunkZ);
        }
        Block block = world.getBlockAt(pos);
        if (block.getType() == Material.LIGHT && block.getBlockData() instanceof Light lightData && lightData.getLevel() == light) {
            block.setType(Material.AIR);
        }
    }
}
