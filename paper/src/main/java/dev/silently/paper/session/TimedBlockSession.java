package dev.silently.paper.session;

import dev.silently.paper.PluginLang;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TimedBlockSession implements ActiveSession {
    public static final double LOOK_DISTANCE = 12.0;
    private static final Map<String, TimedBlockSession> active = new HashMap<>();
    private static boolean registered;

    private final String eventId;
    private final World world;
    private final UUID playerId;
    private final Location pos;
    private final BlockData original;
    private final BlockData expected;
    private final long endTick;
    private final boolean restore;
    private final double approachDistance;
    private final boolean vanishOnLook;
    private final String statusKey;
    private boolean consumed;
    private boolean finished;

    public TimedBlockSession(
            String eventId,
            World world,
            UUID playerId,
            Location pos,
            BlockData original,
            BlockData expected,
            long endTick,
            boolean restore,
            double approachDistance,
            boolean vanishOnLook,
            String statusKey
    ) {
        this.eventId = eventId;
        this.world = world;
        this.playerId = playerId;
        this.pos = pos.clone();
        this.original = original.clone();
        this.expected = expected.clone();
        this.endTick = endTick;
        this.restore = restore;
        this.approachDistance = approachDistance;
        this.vanishOnLook = vanishOnLook;
        this.statusKey = statusKey;
    }

    public static void register(JavaPlugin plugin) {
        if (registered) {
            return;
        }
        Bukkit.getPluginManager().registerEvents(new BreakListener(), plugin);
        registered = true;
    }

    public static boolean isTracked(World world, Location pos) {
        return active.containsKey(key(world, pos));
    }

    public static void markBroken(World world, Location pos) {
        TimedBlockSession session = active.get(key(world, pos));
        if (session != null) {
            session.consumed = true;
            session.finished = true;
        }
    }

    @Override
    public String eventId() {
        return eventId;
    }

    @Override
    public UUID playerId() {
        return playerId;
    }

    @Override
    public boolean replacesPrevious() {
        return false;
    }

    @Override
    public void onStart() {
        active.put(key(world, pos), this);
    }

    @Override
    public void onStop() {
        active.remove(key(world, pos), this);
        if (restore && !consumed) {
            restore();
        }
    }

    @Override
    public void tick() {
        if (finished) {
            return;
        }
        Block block = world.getBlockAt(pos);
        if (!block.getBlockData().matches(expected)) {
            consumed = true;
            finished = true;
            return;
        }
        Player player = Bukkit.getPlayer(playerId);
        if (player != null && player.getWorld() == world) {
            if (approachDistance > 0.0 && player.getLocation().distanceSquared(pos.clone().add(0.5, 0.5, 0.5)) <= approachDistance * approachDistance) {
                finished = true;
                return;
            }
            if (vanishOnLook && lookingAt(player)) {
                finished = true;
                return;
            }
        }
        if (world.getGameTime() >= endTick) {
            finished = true;
        }
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public void appendStatus(List<Component> lines) {
        if (statusKey == null) {
            return;
        }
        Player player = Bukkit.getPlayer(playerId);
        Component name = player == null
                ? PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString())
                : player.displayName();
        lines.add(PluginLang.translatableArgs(statusKey, name, pos.getBlockX(), pos.getBlockY(), pos.getBlockZ()));
    }

    private boolean lookingAt(Player player) {
        RayTraceResult hit = player.rayTraceBlocks(LOOK_DISTANCE);
        if (hit != null && hit.getHitBlock() != null && hit.getHitBlock().getLocation().equals(pos)) {
            return true;
        }
        Vector eye = player.getEyeLocation().toVector();
        Vector look = player.getEyeLocation().getDirection().normalize();
        Vector toward = pos.clone().add(0.5, 0.5, 0.5).toVector().subtract(eye);
        if (toward.lengthSquared() < 1.0E-4) {
            return true;
        }
        return toward.normalize().dot(look) > 0.92 && toward.length() <= LOOK_DISTANCE;
    }

    private void restore() {
        Block block = world.getBlockAt(pos);
        if (block.getBlockData().matches(expected)) {
            block.setBlockData(original);
        }
    }

    private static String key(World world, Location pos) {
        return world.getUID() + ":" + pos.getBlockX() + ":" + pos.getBlockY() + ":" + pos.getBlockZ();
    }

    private static final class BreakListener implements Listener {
        @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
        public void onBreak(BlockBreakEvent event) {
            markBroken(event.getBlock().getWorld(), event.getBlock().getLocation());
        }
    }
}
