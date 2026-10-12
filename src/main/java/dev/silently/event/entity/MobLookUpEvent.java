package dev.silently.event.entity;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.session.ActiveSession;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MobLookUpEvent implements AmbientEvent {
    public static final String ID = "look_up";
    private static final Map<Integer, LookUpSession> byMob = new HashMap<>();

    static {
        NeoForge.EVENT_BUS.addListener(MobLookUpEvent::onEntityTick);
    }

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
        List<Mob> mobs = player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16.0), Mob::isAlive);
        mobs.sort(Comparator.comparingDouble(mob -> mob.distanceToSqr(player)));
        if (mobs.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.look_up.failure"));
        }
        Mob mob = mobs.getFirst();
        int seconds = 12 + player.getRandom().nextInt(17);
        long end = player.serverLevel().getGameTime() + seconds * 20L;
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.look_up.success", mob.getName(), seconds),
                new LookUpSession(player.serverLevel(), player.getUUID(), mob, end)
        );
    }

    private static void onEntityTick(EntityTickEvent.Post event) {
        if (byMob.isEmpty() || event.getEntity().level().isClientSide() || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        LookUpSession session = byMob.get(mob.getId());
        if (session == null) {
            return;
        }
        mob.setXRot(-90.0F);
        mob.setYHeadRot(mob.getYRot());
        mob.hasImpulse = true;
    }

    private static final class LookUpSession implements ActiveSession {
        private final ServerLevel level;
        private final UUID playerId;
        private final int mobId;
        private final int chunkX;
        private final int chunkZ;
        private final boolean hadNoAi;
        private final long endTick;
        private boolean stopped;

        private LookUpSession(ServerLevel level, UUID playerId, Mob mob, long endTick) {
            this.level = level;
            this.playerId = playerId;
            this.mobId = mob.getId();
            this.chunkX = mob.blockPosition().getX() >> 4;
            this.chunkZ = mob.blockPosition().getZ() >> 4;
            this.hadNoAi = mob.isNoAi();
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
            byMob.put(mobId, this);
            Mob mob = mob();
            if (mob == null) {
                stopped = true;
                return;
            }
            mob.getNavigation().stop();
            mob.setNoAi(true);
            mob.setXRot(-90.0F);
            mob.setYHeadRot(mob.getYRot());
            mob.hasImpulse = true;
        }

        @Override
        public void onStop() {
            if (stopped) {
                return;
            }
            stopped = true;
            byMob.remove(mobId, this);
            if (level.getChunkSource().getChunkNow(chunkX, chunkZ) == null) {
                level.getChunk(chunkX, chunkZ);
            }
            Mob mob = mob();
            if (mob != null && mob.isAlive()) {
                mob.setNoAi(hadNoAi);
                mob.setXRot(0.0F);
            }
        }

        @Override
        public boolean isFinished() {
            if (stopped || level.getGameTime() >= endTick) {
                return true;
            }
            Mob mob = mob();
            return mob != null && !mob.isAlive();
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(Component.translatable("commands.silently.scheduler.look_up", name()));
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
