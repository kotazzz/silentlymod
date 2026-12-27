package dev.silently.paper.event.entity;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class ArmorLookEvent implements AmbientEvent {
    public static final String ID = "armor_look";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 9;
    }

    @Override
    public TriggerResult trigger(Player player) {
        List<ArmorStand> stands = new ArrayList<>();
        for (Entity entity : player.getNearbyEntities(12, 12, 12)) {
            if (entity instanceof ArmorStand armorStand) {
                stands.add(armorStand);
            }
        }
        stands.sort(Comparator.comparingDouble(stand -> stand.getLocation().distanceSquared(player.getLocation())));
        if (stands.size() > 6) {
            stands = new ArrayList<>(stands.subList(0, 6));
        }
        if (stands.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.armor_look.failure"));
        }
        UUID[] ids = new UUID[stands.size()];
        for (int i = 0; i < stands.size(); i++) {
            ids[i] = stands.get(i).getUniqueId();
        }
        int seconds = 8 + ThreadLocalRandom.current().nextInt(7);
        long end = player.getWorld().getGameTime() + seconds * 20L;
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.armor_look.success", ids.length, seconds),
                new LookSession(player.getWorld(), player.getUniqueId(), ids, end)
        );
    }

    private static final class LookSession implements ActiveSession {
        private final World world;
        private final UUID playerId;
        private final UUID[] ids;
        private final long endTick;

        private LookSession(World world, UUID playerId, UUID[] ids, long endTick) {
            this.world = world;
            this.playerId = playerId;
            this.ids = ids;
            this.endTick = endTick;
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
        }

        @Override
        public void onStop() {
        }

        @Override
        public void tick() {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null || player.getWorld() != world) {
                return;
            }
            for (UUID id : ids) {
                Entity entity = Bukkit.getEntity(id);
                if (!(entity instanceof ArmorStand stand)) {
                    continue;
                }
                double dx = player.getX() - stand.getX();
                double dz = player.getZ() - stand.getZ();
                float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
                stand.setRotation(yaw, stand.getLocation().getPitch());
            }
        }

        @Override
        public boolean isFinished() {
            return world.getGameTime() >= endTick;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(PluginLang.translatableArgs("commands.silently.scheduler.armor_look", name(), ids.length));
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