package dev.silently.paper.event;

import dev.silently.paper.PluginLang;

import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.query.NearbyFurnaces;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class FurnaceLitEvent implements AmbientEvent {
    public static final String ID = "furnace";
    public static final int RADIUS = 32;

    @Override
    public String id() {
        return ID;
    }

    private static boolean isFurnaceBlock(Material type) {
        return type == Material.FURNACE || type == Material.BLAST_FURNACE || type == Material.SMOKER;
    }

    @Override
    public TriggerResult trigger(Player player) {
        FurnaceLitSession.ensureListeners();
        Location pos = NearbyFurnaces.findIdle(
                player.getWorld(),
                player.getLocation(),
                RADIUS,
                location -> FurnaceLitSession.isTracked(location)
        );
        if (pos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.furnace.failure", RADIUS));
        }
        Block block = pos.getBlock();
        if (!(block.getBlockData() instanceof Lightable lightable)) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.furnace.failure", RADIUS));
        }
        Lightable lit = (Lightable) lightable.clone();
        lit.setLit(true);
        block.setBlockData(lit);
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.furnace.success", pos.getBlockX(), pos.getBlockY(), pos.getBlockZ()),
                new FurnaceLitSession(player.getUniqueId(), pos.clone())
        );
    }

    public static final class FurnaceLitSession implements ActiveSession {
        private static final Map<Place, FurnaceLitSession> active = new HashMap<>();
        private static boolean listenersRegistered;
        private static Listener listenerHolder;

        private final UUID playerId;
        private final Place place;
        private boolean finished;

        FurnaceLitSession(UUID playerId, Location pos) {
            this.playerId = playerId;
            this.place = new Place(pos.getWorld().getUID(), pos.getBlockX(), pos.getBlockY(), pos.getBlockZ());
        }

        static void ensureListeners() {
            if (listenersRegistered) {
                return;
            }
            SilentlyPaperPlugin plugin = SilentlyPaperPlugin.get();
            if (plugin == null) {
                return;
            }
            listenersRegistered = true;
            listenerHolder = new Listener() {
                @EventHandler
                public void onClose(InventoryCloseEvent event) {
                    FurnaceLitSession.onInventoryClose(event);
                }
            };
            Bukkit.getPluginManager().registerEvents(listenerHolder, plugin);
        }

        public static boolean isTracked(Location location) {
            return active.containsKey(Place.of(location));
        }

        @Override
        public String eventId() {
            return ID;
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
        }

        @Override
        public void tick() {
            if (finished) {
                return;
            }
            World world = Bukkit.getWorld(place.worldId());
            if (world == null || !world.isChunkLoaded(place.x() >> 4, place.z() >> 4)) {
                return;
            }
            Block block = world.getBlockAt(place.x(), place.y(), place.z());
            if (!FurnaceLitEvent.isFurnaceBlock(block.getType())) {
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
                    "commands.silently.scheduler.furnace",
                    playerName(),
                    place.x(),
                    place.y(),
                    place.z()
            ));
        }

        private void extinguish() {
            World world = Bukkit.getWorld(place.worldId());
            if (world == null || !world.isChunkLoaded(place.x() >> 4, place.z() >> 4)) {
                return;
            }
            Block block = world.getBlockAt(place.x(), place.y(), place.z());
            if (!(block.getBlockData() instanceof Lightable lightable)) {
                return;
            }
            boolean burning = false;
            BlockState state = block.getState();
            if (state instanceof org.bukkit.block.Furnace furnace) {
                burning = furnace.getBurnTime() > 0;
            }
            if (!burning) {
                Lightable unlit = (Lightable) lightable.clone();
                unlit.setLit(false);
                block.setBlockData(unlit);
            }
        }

        private Component playerName() {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null) {
                return PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString());
            }
            return player.displayName();
        }

        private static void onInventoryClose(InventoryCloseEvent event) {
            InventoryHolder holder = event.getInventory().getHolder();
            if (!(holder instanceof org.bukkit.block.Furnace furnace)) {
                return;
            }
            FurnaceLitSession session = active.get(Place.of(furnace.getLocation()));
            if (session == null) {
                return;
            }
            session.extinguish();
            session.finished = true;
        }

        private record Place(UUID worldId, int x, int y, int z) {
            static Place of(Location location) {
                return new Place(
                        Objects.requireNonNull(location.getWorld()).getUID(),
                        location.getBlockX(),
                        location.getBlockY(),
                        location.getBlockZ()
                );
            }
        }
    }
}