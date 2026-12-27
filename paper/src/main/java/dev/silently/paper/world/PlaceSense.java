package dev.silently.paper.world;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class PlaceSense {
    public static final float LOOK_UP_PITCH = -25.0F;

    private PlaceSense() {
    }

    public static boolean lookingUp(Player player) {
        return player.getLocation().getPitch() < LOOK_UP_PITCH;
    }

    public static boolean underRoof(Player player) {
        Location eye = player.getEyeLocation();
        World world = eye.getWorld();
        int x = eye.getBlockX();
        int y = eye.getBlockY();
        int z = eye.getBlockZ();
        for (int step = 1; step <= 8; step++) {
            Block block = world.getBlockAt(x, y + step, z);
            if (!block.isEmpty() && block.getType().isOccluding()) {
                return true;
            }
        }
        return false;
    }

    public static boolean highAndBright(Player player) {
        Location eye = player.getEyeLocation();
        World world = eye.getWorld();
        return eye.getY() >= world.getSeaLevel()
                && world.getBlockAt(eye).getLightFromSky() >= 12;
    }

    public static boolean lowAndDark(Player player) {
        Location eye = player.getEyeLocation();
        return eye.getY() < 48.0
                && eye.getBlock().getLightLevel() <= 4;
    }

    public static boolean darkOrNight(Player player) {
        Location eye = player.getEyeLocation();
        return !player.getWorld().isDayTime() || eye.getBlock().getLightLevel() <= 7;
    }

    public static boolean hungry(Player player) {
        return player.getFoodLevel() <= 14;
    }

    public static boolean walking(Player player) {
        if (!player.isOnGround()) {
            return false;
        }
        Vector velocity = player.getVelocity();
        double horizontal = velocity.getX() * velocity.getX() + velocity.getZ() * velocity.getZ();
        return horizontal > 0.008;
    }
}