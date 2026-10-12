package dev.silently.event.entity;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.session.ActiveSession;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;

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
    public TriggerResult trigger(ServerPlayer player) {
        List<ArmorStand> stands = player.serverLevel().getEntitiesOfClass(
                ArmorStand.class,
                player.getBoundingBox().inflate(16.0),
                stand -> !stand.isNoGravity()
        );
        stands.sort(Comparator.comparingDouble(stand -> stand.distanceToSqr(player)));
        if (stands.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.armor_float.failure"));
        }
        ArmorStand stand = stands.getFirst();
        return TriggerResult.ok(
                Component.translatable(
                        "commands.silently.event.armor_float.success",
                        stand.blockPosition().getX(),
                        stand.blockPosition().getY(),
                        stand.blockPosition().getZ()
                ),
                new FloatSession(player.serverLevel(), player.getUUID(), stand)
        );
    }

    private static final class FloatSession implements ActiveSession {
        private final ServerLevel level;
        private final UUID playerId;
        private final int standId;
        private final double x;
        private final double y;
        private final double z;
        private final boolean hadNoGravity;
        private boolean dropped;

        private FloatSession(ServerLevel level, UUID playerId, ArmorStand stand) {
            this.level = level;
            this.playerId = playerId;
            this.standId = stand.getId();
            this.x = stand.getX();
            this.y = stand.getY();
            this.z = stand.getZ();
            this.hadNoGravity = stand.isNoGravity();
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
            stand.setNoGravity(true);
            stand.teleportTo(x, y + LIFT, z);
            stand.hasImpulse = true;
        }

        @Override
        public void onStop() {
            drop();
        }

        @Override
        public void tick() {
            BlockPos place = BlockPos.containing(x, y, z);
            if (level.getChunkSource().getChunkNow(place.getX() >> 4, place.getZ() >> 4) == null) {
                return;
            }
            ArmorStand stand = stand();
            if (stand == null || !stand.isAlive()) {
                dropped = true;
                return;
            }
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
            if (player != null && player.level() == level && player.distanceToSqr(stand) < DROP_DISTANCE * DROP_DISTANCE) {
                dropped = true;
            }
        }

        @Override
        public boolean isFinished() {
            return dropped;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(Component.translatable("commands.silently.scheduler.armor_float", name(), (int) x, (int) y, (int) z));
        }

        private void drop() {
            int chunkX = BlockPos.containing(x, y, z).getX() >> 4;
            int chunkZ = BlockPos.containing(x, y, z).getZ() >> 4;
            if (level.getChunkSource().getChunkNow(chunkX, chunkZ) == null) {
                level.getChunk(chunkX, chunkZ);
            }
            ArmorStand stand = stand();
            if (stand == null) {
                return;
            }
            stand.teleportTo(x, y, z);
            stand.setNoGravity(hadNoGravity);
            stand.hasImpulse = true;
        }

        private ArmorStand stand() {
            return level.getEntity(standId) instanceof ArmorStand stand ? stand : null;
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
