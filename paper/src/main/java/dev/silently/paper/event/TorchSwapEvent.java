package dev.silently.paper.event;

import dev.silently.paper.PluginLang;

import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.query.NearbyTorches;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class TorchSwapEvent implements AmbientEvent {
    public static final String ID = "torch";
    public static final int RADIUS = 16;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(Player player) {
        TorchSwapSession.ensureListeners();
        NearbyTorches.Found found = NearbyTorches.findNearest(player.getLocation(), RADIUS);
        if (found == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.torch.failure", RADIUS));
        }
        BlockData replacement = replacement(found.original());
        if (replacement == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.torch.failure", RADIUS));
        }
        Block block = found.location().getBlock();
        block.setBlockData(replacement);
        return TriggerResult.ok(
                PluginLang.translatableArgs(
                        "commands.silently.event.torch.success",
                        found.location().getBlockX(),
                        found.location().getBlockY(),
                        found.location().getBlockZ()
                ),
                new TorchSwapSession(player.getUniqueId(), found.location(), found.original())
        );
    }

    private static BlockData replacement(BlockData state) {
        if (state.getMaterial() == Material.WALL_TORCH && state instanceof Directional wallTorch) {
            BlockData replacement = Material.REDSTONE_WALL_TORCH.createBlockData();
            if (replacement instanceof Directional directional) {
                directional.setFacing(wallTorch.getFacing());
            }
            if (replacement instanceof Lightable lightable) {
                lightable.setLit(true);
            }
            return replacement;
        }
        if (state.getMaterial() == Material.TORCH) {
            BlockData replacement = Material.REDSTONE_TORCH.createBlockData();
            if (replacement instanceof Lightable lightable) {
                lightable.setLit(true);
            }
            return replacement;
        }
        return null;
    }

    public static final class TorchSwapSession implements ActiveSession {
        public static final int LOOK_TICKS = 40;
        public static final double LOOK_DISTANCE = 8.0;

        private static final Map<Place, TorchSwapSession> active = new HashMap<>();
        private static boolean listenersRegistered;

        private final UUID playerId;
        private final Place place;
        private final BlockData original;
        private int lookTicks;
        private boolean consumed;
        private boolean finished;

        TorchSwapSession(UUID playerId, Location pos, BlockData original) {
            this.playerId = playerId;
            this.place = Place.of(pos);
            this.original = original.clone();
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
            Bukkit.getPluginManager().registerEvents(new Listener() {
                @EventHandler(priority = EventPriority.LOWEST)
                public void onBreak(BlockBreakEvent event) {
                    TorchSwapSession session = active.get(Place.of(event.getBlock().getLocation()));
                    if (session == null) {
                        return;
                    }
                    session.consumed = true;
                    session.finished = true;
                    event.setDropItems(false);
                    event.getBlock().getWorld().dropItemNaturally(
                            event.getBlock().getLocation().add(0.5, 0.5, 0.5),
                            new ItemStack(Material.TORCH)
                    );
                }
            }, plugin);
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
        public void onStart() {
            active.put(place, this);
        }

        @Override
        public void onStop() {
            active.remove(place, this);
            if (!consumed) {
                restore();
            }
        }

        @Override
        public void tick() {
            if (finished) {
                return;
            }
            World world = Bukkit.getWorld(place.worldId());
            if (world != null && world.isChunkLoaded(place.x() >> 4, place.z() >> 4)) {
                Material type = world.getBlockAt(place.x(), place.y(), place.z()).getType();
                if (type != Material.REDSTONE_TORCH && type != Material.REDSTONE_WALL_TORCH) {
                    consumed = true;
                    finished = true;
                    return;
                }
            }
            Player player = Bukkit.getPlayer(playerId);
            if (player == null || !player.isOnline()) {
                lookTicks = 0;
                return;
            }
            if (!player.getWorld().getUID().equals(place.worldId())) {
                lookTicks = 0;
                return;
            }
            Block target = player.getTargetBlockExact((int) LOOK_DISTANCE);
            if (target != null
                    && target.getX() == place.x()
                    && target.getY() == place.y()
                    && target.getZ() == place.z()) {
                lookTicks++;
                if (lookTicks >= LOOK_TICKS) {
                    finished = true;
                }
            } else {
                lookTicks = 0;
            }
        }

        @Override
        public boolean isFinished() {
            return finished;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(PluginLang.translatableArgs(
                    "commands.silently.scheduler.torch",
                    playerName(),
                    place.x(),
                    place.y(),
                    place.z()
            ));
        }

        private void restore() {
            World world = Bukkit.getWorld(place.worldId());
            if (world == null) {
                return;
            }
            if (!world.isChunkLoaded(place.x() >> 4, place.z() >> 4)) {
                world.getChunkAt(place.x() >> 4, place.z() >> 4);
            }
            Block block = world.getBlockAt(place.x(), place.y(), place.z());
            Material type = block.getType();
            if (type == Material.REDSTONE_TORCH || type == Material.REDSTONE_WALL_TORCH) {
                block.setBlockData(original);
            }
        }

        private Component playerName() {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null) {
                return PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString());
            }
            return player.displayName();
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