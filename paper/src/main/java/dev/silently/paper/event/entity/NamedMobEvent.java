package dev.silently.paper.event.entity;

import dev.silently.paper.PluginLang;
import dev.silently.paper.ambient.PhraseLists;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class NamedMobEvent implements AmbientEvent {
    public static final String ID = "named_mob";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public TriggerResult trigger(Player player) {
        BoundingBox box = player.getBoundingBox().expand(56.0, 56.0, 56.0);
        List<Mob> mobs = new ArrayList<>();
        for (Mob mob : player.getWorld().getEntitiesByClass(Mob.class)) {
            if (!mob.isValid() || mob.isDead() || mob.getLocation().distance(player.getLocation()) < 31.0) {
                continue;
            }
            if (!box.overlaps(mob.getBoundingBox())) {
                continue;
            }
            mobs.add(mob);
        }
        mobs.sort(Comparator.comparingDouble(mob -> mob.getLocation().distanceSquared(player.getLocation())));
        if (mobs.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.named_mob.failure"));
        }
        Mob mob = mobs.getFirst();
        String key = PhraseLists.mobName(ThreadLocalRandom.current());
        long end = player.getWorld().getGameTime() + 20L * 60 * 4;
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.named_mob.success", PluginLang.translatableArgs(key)),
                new NameSession(player.getWorld(), player.getUniqueId(), mob.getUniqueId(), key, end)
        );
    }

    private static final class NameSession implements ActiveSession {
        private final World world;
        private final UUID playerId;
        private final UUID mobId;
        private final String key;
        private final long endTick;
        private Component previousName;
        private boolean previousVisible;
        private boolean stopped;

        private NameSession(World world, UUID playerId, UUID mobId, String key, long endTick) {
            this.world = world;
            this.playerId = playerId;
            this.mobId = mobId;
            this.key = key;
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
            Mob mob = mob();
            if (mob == null) {
                stopped = true;
                return;
            }
            previousName = mob.customName();
            previousVisible = mob.isCustomNameVisible();
            mob.customName(PluginLang.translatableArgs(key));
            mob.setCustomNameVisible(true);
        }

        @Override
        public void onStop() {
            if (stopped) {
                return;
            }
            stopped = true;
            Mob mob = mob();
            if (mob == null) {
                return;
            }
            mob.customName(previousName);
            mob.setCustomNameVisible(previousVisible);
        }

        @Override
        public void tick() {
            Mob mob = mob();
            if (mob == null || mob.isDead()) {
                stopped = true;
                return;
            }
            Player player = Bukkit.getPlayer(playerId);
            if (player == null || !player.isOnline()) {
                return;
            }
            if (player.getWorld().equals(world) && player.getLocation().distanceSquared(mob.getLocation()) < 30.0 * 30.0) {
                stopped = true;
            }
        }

        @Override
        public boolean isFinished() {
            return stopped || world.getGameTime() >= endTick;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(PluginLang.translatableArgs(
                    "commands.silently.scheduler.named_mob",
                    playerName(),
                    PluginLang.translatableArgs(key)
            ));
        }

        private Mob mob() {
            for (Mob candidate : world.getEntitiesByClass(Mob.class)) {
                if (candidate.getUniqueId().equals(mobId)) {
                    return candidate;
                }
            }
            return null;
        }

        private Component playerName() {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null) {
                return PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString());
            }
            return player.displayName();
        }
    }
}