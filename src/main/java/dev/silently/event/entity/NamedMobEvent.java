package dev.silently.event.entity;

import dev.silently.ambient.PhraseLists;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.session.ActiveSession;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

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
    public TriggerResult trigger(ServerPlayer player) {
        AABB box = player.getBoundingBox().inflate(56.0);
        List<Mob> mobs = player.serverLevel().getEntitiesOfClass(Mob.class, box, mob -> mob.isAlive() && mob.distanceTo(player) >= 31.0);
        mobs.sort(Comparator.comparingDouble(mob -> mob.distanceToSqr(player)));
        if (mobs.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.named_mob.failure"));
        }
        Mob mob = mobs.getFirst();
        String key = PhraseLists.mobName(player.getRandom());
        long end = player.serverLevel().getGameTime() + 20L * 60 * 4;
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.named_mob.success", Component.translatable(key)),
                new NameSession(player.serverLevel(), player.getUUID(), mob, key, end)
        );
    }

    private static final class NameSession implements ActiveSession {
        private final ServerLevel level;
        private final UUID playerId;
        private final int mobId;
        private final int chunkX;
        private final int chunkZ;
        private final Component previousName;
        private final boolean previousVisible;
        private final String key;
        private final long endTick;
        private boolean stopped;

        private NameSession(ServerLevel level, UUID playerId, Mob mob, String key, long endTick) {
            this.level = level;
            this.playerId = playerId;
            this.mobId = mob.getId();
            this.chunkX = mob.blockPosition().getX() >> 4;
            this.chunkZ = mob.blockPosition().getZ() >> 4;
            this.previousName = mob.getCustomName();
            this.previousVisible = mob.isCustomNameVisible();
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
            mob.setCustomName(Component.translatable(key));
            mob.setCustomNameVisible(true);
        }

        @Override
        public void onStop() {
            if (stopped) {
                return;
            }
            stopped = true;
            if (level.getChunkSource().getChunkNow(chunkX, chunkZ) == null) {
                level.getChunk(chunkX, chunkZ);
            }
            Mob mob = mob();
            if (mob == null) {
                return;
            }
            mob.setCustomName(previousName);
            mob.setCustomNameVisible(previousVisible);
        }

        @Override
        public void tick() {
            Mob mob = mob();
            if (mob == null) {
                return;
            }
            if (!mob.isAlive()) {
                stopped = true;
                return;
            }
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
            if (player == null) {
                return;
            }
            if (player.level() == mob.level() && player.distanceToSqr(mob) < 30.0 * 30.0) {
                stopped = true;
            }
        }

        @Override
        public boolean isFinished() {
            return stopped || level.getGameTime() >= endTick;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(Component.translatable("commands.silently.scheduler.named_mob", name(), Component.translatable(key)));
        }

        private Mob mob() {
            return level.getEntity(mobId) instanceof Mob mob ? mob : null;
        }

        private Component name() {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
            if (player == null) {
                return Component.translatable("commands.silently.scheduler.offline", playerId.toString());
            }
            return player.getDisplayName();
        }
    }
}
