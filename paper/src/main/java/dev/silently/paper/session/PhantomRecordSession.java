package dev.silently.paper.session;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.world.PhantomRecordEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Jukebox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PhantomRecordSession implements ActiveSession {
    private static final Map<Place, PhantomRecordSession> active = new HashMap<>();
    private static boolean registered;

    private final World world;
    private final UUID playerId;
    private final Location pos;
    private final Place place;
    private boolean finished;

    public PhantomRecordSession(World world, UUID playerId, Location pos) {
        this.world = world;
        this.playerId = playerId;
        this.pos = pos.clone();
        this.place = new Place(world.getUID(), pos.getBlockX(), pos.getBlockY(), pos.getBlockZ());
    }

    public static void register(JavaPlugin plugin) {
        if (registered) {
            return;
        }
        Bukkit.getPluginManager().registerEvents(new PhantomRecordSessionListener(), plugin);
        registered = true;
    }

    public static boolean isTracked(World world, Location pos) {
        return active.containsKey(new Place(world.getUID(), pos.getBlockX(), pos.getBlockY(), pos.getBlockZ()));
    }

    @Override
    public String eventId() {
        return PhantomRecordEvent.ID;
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
        active.put(place, this);
    }

    @Override
    public void onStop() {
        active.remove(place, this);
        silence();
    }

    @Override
    public void tick() {
        if (finished) {
            return;
        }
        if (!world.isChunkLoaded(pos.getBlockX() >> 4, pos.getBlockZ() >> 4)) {
            return;
        }
        Block block = world.getBlockAt(pos);
        if (!(block.getState() instanceof Jukebox jukebox)) {
            finished = true;
            return;
        }
        ItemStack record = jukebox.getRecord();
        if (record == null
                || record.getType() != Material.MUSIC_DISC_13
                || !jukebox.isPlaying()) {
            finished = true;
        }
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public void appendStatus(List<Component> lines) {
        lines.add(PluginLang.translatableArgs(
                "commands.silently.scheduler.phantom_record",
                playerName(),
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }

    void finishFromWorld() {
        finished = true;
        silence();
    }

    private void silence() {
        if (!world.isChunkLoaded(pos.getBlockX() >> 4, pos.getBlockZ() >> 4)) {
            return;
        }
        Block block = world.getBlockAt(pos);
        if (!(block.getState() instanceof Jukebox jukebox)) {
            return;
        }
        ItemStack record = jukebox.getRecord();
        if (record != null && record.getType() == Material.MUSIC_DISC_13) {
            jukebox.setRecord(new ItemStack(Material.AIR));
            jukebox.update(true, false);
        }
    }

    private Component playerName() {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            return PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString());
        }
        return player.displayName();
    }

    private static PhantomRecordSession sessionAt(World world, Location at) {
        return active.get(new Place(world.getUID(), at.getBlockX(), at.getBlockY(), at.getBlockZ()));
    }

    private record Place(UUID worldId, int x, int y, int z) {
    }

    private static final class PhantomRecordSessionListener implements Listener {
        @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
        public void onRightClick(PlayerInteractEvent event) {
            if (event.getClickedBlock() == null) {
                return;
            }
            PhantomRecordSession session = sessionAt(event.getClickedBlock().getWorld(), event.getClickedBlock().getLocation());
            if (session == null || session.finished) {
                return;
            }
            if (event.getAction().isRightClick()
                    && event.getPlayer().isSneaking()
                    && event.getItem() != null
                    && !event.getItem().getType().isAir()) {
                return;
            }
            session.finishFromWorld();
            event.setCancelled(true);
        }

        @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
        public void onBlockBreak(BlockBreakEvent event) {
            PhantomRecordSession session = sessionAt(event.getBlock().getWorld(), event.getBlock().getLocation());
            if (session == null) {
                return;
            }
            session.finishFromWorld();
        }
    }
}