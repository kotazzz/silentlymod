package dev.silently.event.entity;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.session.ActiveSession;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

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
    public TriggerResult trigger(ServerPlayer player) {
        List<ArmorStand> stands = player.serverLevel().getEntitiesOfClass(
                ArmorStand.class,
                player.getBoundingBox().inflate(12.0)
        );
        stands.sort(Comparator.comparingDouble(stand -> stand.distanceToSqr(player)));
        if (stands.size() > 6) {
            stands = new ArrayList<>(stands.subList(0, 6));
        }
        if (stands.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.armor_look.failure"));
        }
        int[] ids = new int[stands.size()];
        for (int i = 0; i < stands.size(); i++) {
            ids[i] = stands.get(i).getId();
        }
        int seconds = 8 + player.getRandom().nextInt(7);
        long end = player.serverLevel().getGameTime() + seconds * 20L;
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.armor_look.success", ids.length, seconds),
                new LookSession(player.serverLevel(), player.getUUID(), ids, end)
        );
    }

    private static final class LookSession implements ActiveSession {
        private final ServerLevel level;
        private final UUID playerId;
        private final int[] ids;
        private final long endTick;

        private LookSession(ServerLevel level, UUID playerId, int[] ids, long endTick) {
            this.level = level;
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
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
            if (player == null || player.level() != level) {
                return;
            }
            for (int id : ids) {
                if (level.getEntity(id) instanceof ArmorStand stand) {
                    double dx = player.getX() - stand.getX();
                    double dz = player.getZ() - stand.getZ();
                    float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                    stand.setYRot(yaw);
                    stand.setYBodyRot(yaw);
                    stand.setYHeadRot(yaw);
                    stand.hasImpulse = true;
                }
            }
        }

        @Override
        public boolean isFinished() {
            return level.getGameTime() >= endTick;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(Component.translatable("commands.silently.scheduler.armor_look", name(), ids.length));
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
