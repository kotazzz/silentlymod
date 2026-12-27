package dev.silently.paper.event.entity;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class ArmorFloatEvent implements AmbientEvent {
    public static final String ID = "armor_float";
    public static final double LIFT = 0.2;
    public static final double DROP_DISTANCE = 3.0;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 7;
    }

    @Override
    public TriggerResult trigger(Player player) {
        List<ArmorStand> stands = new ArrayList<>();
        for (Entity entity : player.getNearbyEntities(16, 16, 16)) {
            if (entity instanceof ArmorStand armorStand && armorStand.hasGravity()) {
                stands.add(armorStand);
            }
        }
        stands.sort(Comparator.comparingDouble(stand -> stand.getLocation().distanceSquared(player.getLocation())));
        if (stands.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.armor_float.failure"));
        }
        ArmorStand stand = stands.getFirst();
        Location at = stand.getLocation();
        return TriggerResult.ok(
                PluginLang.translatableArgs(
                        "commands.silently.event.armor_float.success",
                        at.getBlockX(),
                        at.getBlockY(),
                        at.getBlockZ()
                ),
                new FloatSession(player.getWorld(), player.getUniqueId(), stand)
        );
    }

    private static final class FloatSession implements ActiveSession {
        private final World world;
        private final UUID playerId;
        private final UUID standId;
        private final double x;
        private final double y;
        private final double z;
        private final float yaw;
        private final float pitch;
        private final boolean hadGravity;
        private boolean dropped;

        private FloatSession(World world, UUID playerId, ArmorStand stand) {
            this.world = world;
            this.playerId = playerId;
            this.standId = stand.getUniqueId();
            Location at = stand.getLocation();
            this.x = at.getX();
            this.y = at.getY();
            this.z = at.getZ();
            this.yaw = at.getYaw();
            this.pitch = at.getPitch();
            this.hadGravity = stand.hasGravity();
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
            ArmorStand stand = stand();
            if (stand == null) {
                dropped = true;
                return;
            }
            stand.setGravity(false);
            stand.teleport(new Location(world, x, y + LIFT, z, yaw, pitch));
        }

        @Override
        public void onStop() {
            drop();
        }

        @Override
        public void tick() {
            if (!world.isChunkLoaded(((int) x) >> 4, ((int) z) >> 4)) {
                return;
            }
            ArmorStand stand = stand();
            if (stand == null || !stand.isValid() || stand.isDead()) {
                dropped = true;
                return;
            }
            Player player = Bukkit.getPlayer(playerId);
            if (player != null && player.getWorld() == world && player.getLocation().distanceSquared(stand.getLocation()) < DROP_DISTANCE * DROP_DISTANCE) {
                dropped = true;
            }
        }

        @Override
        public boolean isFinished() {
            return dropped;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(PluginLang.translatableArgs("commands.silently.scheduler.armor_float", name(), (int) x, (int) y, (int) z));
        }

        private void drop() {
            if (!world.isChunkLoaded(((int) x) >> 4, ((int) z) >> 4)) {
                world.loadChunk(((int) x) >> 4, ((int) z) >> 4);
            }
            ArmorStand stand = stand();
            if (stand == null) {
                return;
            }
            stand.teleport(new Location(world, x, y, z, yaw, pitch));
            stand.setGravity(hadGravity);
        }

        private ArmorStand stand() {
            Entity entity = Bukkit.getEntity(standId);
            return entity instanceof ArmorStand armorStand ? armorStand : null;
        }

        private Component name() {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null) {
                return PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString());
            }
            return player.displayName();
        }
    }
}