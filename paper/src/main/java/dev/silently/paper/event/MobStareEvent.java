package dev.silently.paper.event;

import dev.silently.paper.PluginLang;
import dev.silently.paper.query.NearbyMobs;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class MobStareEvent implements AmbientEvent {
    public static final String ID = "stare";
    public static final double RADIUS = 8.0;
    public static final int MIN_SECONDS = 10;
    public static final int MAX_SECONDS = 60;
    public static final int MAX_MOBS = 24;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(Player player) {
        List<LivingEntity> mobs = NearbyMobs.find(player, RADIUS, MAX_MOBS);
        if (mobs.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.stare.failure", PluginLang.num((int) RADIUS)));
        }
        int seconds = ThreadLocalRandom.current().nextInt(MIN_SECONDS, MAX_SECONDS + 1);
        UUID[] ids = new UUID[mobs.size()];
        for (int i = 0; i < mobs.size(); i++) {
            ids[i] = mobs.get(i).getUniqueId();
        }
        long endTick = Bukkit.getCurrentTick() + seconds * 20L;
        return TriggerResult.ok(
                PluginLang.translatableArgs(
                        "commands.silently.event.stare.success",
                        PluginLang.num(mobs.size()),
                        player.displayName(),
                        PluginLang.num(seconds)
                ),
                new MobStareSession(player.getUniqueId(), ids, endTick, RADIUS)
        );
    }

    public static final class MobStareSession implements ActiveSession {
        private final UUID playerId;
        private final UUID[] mobIds;
        private final long endTick;
        private final double radiusSqr;

        MobStareSession(UUID playerId, UUID[] mobIds, long endTick, double radius) {
            this.playerId = playerId;
            this.mobIds = mobIds;
            this.endTick = endTick;
            this.radiusSqr = radius * radius;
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
            if (player == null || !player.isOnline()) {
                return;
            }
            Location playerLoc = player.getLocation();
            for (UUID mobId : mobIds) {
                LivingEntity mob = findMob(player.getWorld(), mobId);
                if (mob == null) {
                    continue;
                }
                if (mob.getLocation().distanceSquared(playerLoc) > radiusSqr) {
                    continue;
                }
                lookAt(mob, player);
            }
        }

        @Override
        public boolean isFinished() {
            if (Bukkit.getCurrentTick() >= endTick) {
                return true;
            }
            Player player = Bukkit.getPlayer(playerId);
            return player == null || !player.isOnline() || player.isDead();
        }

        @Override
        public void appendStatus(List<Component> lines) {
            Player player = Bukkit.getPlayer(playerId);
            Component playerName = player == null
                    ? PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString())
                    : player.displayName();
            int seconds = remainingSeconds();
            boolean any = false;
            if (player != null) {
                for (UUID mobId : mobIds) {
                    LivingEntity mob = findMob(player.getWorld(), mobId);
                    if (mob == null || mob.isDead()) {
                        continue;
                    }
                    if (mob.getLocation().distanceSquared(player.getLocation()) > radiusSqr) {
                        continue;
                    }
                    Location pos = mob.getLocation();
                    lines.add(PluginLang.translatableArgs(
                            "commands.silently.scheduler.stare.target",
                            playerName,
                            mob.name(),
                            PluginLang.num(pos.getBlockX()),
                            PluginLang.num(pos.getBlockY()),
                            PluginLang.num(pos.getBlockZ()),
                            PluginLang.num(seconds)
                    ));
                    any = true;
                }
            }
            if (!any) {
                lines.add(PluginLang.translatableArgs("commands.silently.scheduler.stare.none", playerName, PluginLang.num(seconds)));
            }
        }

        private int remainingSeconds() {
            long ticks = endTick - Bukkit.getCurrentTick();
            if (ticks <= 0) {
                return 0;
            }
            return (int) ((ticks + 19) / 20);
        }

        private static LivingEntity findMob(org.bukkit.World world, UUID id) {
            var entity = Bukkit.getEntity(id);
            if (entity instanceof LivingEntity living && entity.getWorld().equals(world)) {
                return living;
            }
            return null;
        }

        private static void lookAt(LivingEntity mob, Player player) {
            Location eye = player.getEyeLocation();
            Location mobEye = mob.getEyeLocation();
            double dx = eye.getX() - mobEye.getX();
            double dy = eye.getY() - mobEye.getY();
            double dz = eye.getZ() - mobEye.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float pitch = (float) Math.toDegrees(-Math.atan2(dy, horizontal));
            pitch = Math.max(-90.0f, Math.min(90.0f, pitch));
            mob.setRotation(yaw, pitch);
        }
    }
}