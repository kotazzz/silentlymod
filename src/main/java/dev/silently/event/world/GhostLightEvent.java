package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.LightSpots;
import dev.silently.session.ActiveSession;
import dev.silently.world.PlaceSense;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;

public final class GhostLightEvent implements AmbientEvent {
    public static final String ID = "ghost_light";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 7;
    }

    @Override
    public boolean canAmbient(ServerPlayer player) {
        return PlaceSense.lowAndDark(player);
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        int light = LightSpots.randomGhostLevel(player);
        BlockPos placed = LightSpots.placeBehindLook(level, player, light);
        if (placed == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.ghost_light.failure"));
        }
        long end = level.getGameTime() + 20L * (30 + player.getRandom().nextInt(21));
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.ghost_light.success", light, placed.getX(), placed.getY(), placed.getZ()),
                new GhostLightSession(level, player.getUUID(), placed, light, end)
        );
    }

    private static final class GhostLightSession implements ActiveSession {
        private final ServerLevel level;
        private final UUID playerId;
        private final BlockPos pos;
        private final int light;
        private final long endTick;

        private GhostLightSession(ServerLevel level, UUID playerId, BlockPos pos, int light, long endTick) {
            this.level = level;
            this.playerId = playerId;
            this.pos = pos;
            this.light = light;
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
            remove();
        }

        @Override
        public boolean isFinished() {
            return level.getGameTime() >= endTick;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(Component.translatable(
                    "commands.silently.scheduler.ghost_light",
                    playerName(),
                    pos.getX(),
                    pos.getY(),
                    pos.getZ()
            ));
        }

        private void remove() {
            LightSpots.remove(level, pos, light);
        }

        private Component playerName() {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
            if (player == null) {
                return Component.translatable("commands.silently.scheduler.offline", playerId.toString());
            }
            return player.getDisplayName();
        }
    }
}
