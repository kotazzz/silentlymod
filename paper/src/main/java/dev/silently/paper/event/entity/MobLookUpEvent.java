package dev.silently.paper.event.entity;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class MobLookUpEvent implements AmbientEvent {
    public static final String ID = "look_up";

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
        List<Mob> mobs = new ArrayList<>();
        for (Entity entity : player.getNearbyEntities(16, 16, 16)) {
            if (entity instanceof Mob mob && mob.isValid() && !mob.isDead()) {
                mobs.add(mob);
            }
        }
        mobs.sort(Comparator.comparingDouble(mob -> mob.getLocation().distanceSquared(player.getLocation())));
        if (mobs.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.look_up.failure"));
        }
        Mob mob = mobs.getFirst();
        int seconds = 12 + ThreadLocalRandom.current().nextInt(17);
        long end = player.getWorld().getGameTime() + seconds * 20L;
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.look_up.success", mob.name(), seconds),
                new LookUpSession(player.getWorld(), player.getUniqueId(), mob.getUniqueId(), end)
        );
    }

    private static final class LookUpSession implements ActiveSession {
        private final World world;
        private final UUID playerId;
        private final UUID mobId;
        private final boolean hadAi;
        private final long endTick;
        private boolean stopped;

        private LookUpSession(World world, UUID playerId, UUID mobId, long endTick) {
            this.world = world;
            this.playerId = playerId;
            this.mobId = mobId;
            Mob mob = mob();
            this.hadAi = mob != null && mob.hasAI();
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
            ensureChunk(mob);
            mob.setAI(false);
            mob.setRotation(mob.getLocation().getYaw(), -90.0F);
        }

        @Override
        public void onStop() {
            if (stopped) {
                return;
            }
            stopped = true;
            Mob mob = mob();
            if (mob != null && mob.isValid() && !mob.isDead()) {
                ensureChunk(mob);
                mob.setAI(hadAi);
                mob.setRotation(mob.getLocation().getYaw(), 0.0F);
            }
        }

        @Override
        public void tick() {
            if (stopped) {
                return;
            }
            Mob mob = mob();
            if (mob == null || !mob.isValid() || mob.isDead()) {
                return;
            }
            mob.setRotation(mob.getLocation().getYaw(), -90.0F);
        }

        @Override
        public boolean isFinished() {
            if (stopped || world.getGameTime() >= endTick) {
                return true;
            }
            Mob mob = mob();
            return mob == null || !mob.isValid() || mob.isDead();
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(PluginLang.translatableArgs("commands.silently.scheduler.look_up", name()));
        }

        private Mob mob() {
            Entity entity = Bukkit.getEntity(mobId);
            return entity instanceof Mob mob ? mob : null;
        }

        private static void ensureChunk(Mob mob) {
            World world = mob.getWorld();
            int chunkX = mob.getLocation().getBlockX() >> 4;
            int chunkZ = mob.getLocation().getBlockZ() >> 4;
            if (!world.isChunkLoaded(chunkX, chunkZ)) {
                world.loadChunk(chunkX, chunkZ);
            }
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