package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.LightSpots;
import dev.silently.session.ActiveSession;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;

public final class LightFlickerEvent implements AmbientEvent {
    public static final String ID = "light_flicker";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        int flashes = 1 + player.getRandom().nextInt(4);
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.light_flicker.success", flashes),
                new FlickerSession(player.serverLevel(), player.getUUID(), flashes)
        );
    }

    private static final class FlickerSession implements ActiveSession {
        private final ServerLevel level;
        private final UUID playerId;
        private final int flashes;
        private int done;
        private int wait;
        private BlockPos pos;
        private int light;
        private boolean finished;

        private FlickerSession(ServerLevel level, UUID playerId, int flashes) {
            this.level = level;
            this.playerId = playerId;
            this.flashes = flashes;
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
            flash();
        }

        @Override
        public void onStop() {
            clear();
        }

        @Override
        public void tick() {
            if (finished) {
                return;
            }
            if (pos != null) {
                wait--;
                if (wait <= 0) {
                    clear();
                    wait = 4 + level.random.nextInt(5);
                }
                return;
            }
            wait--;
            if (wait > 0) {
                return;
            }
            if (done >= flashes) {
                finished = true;
                return;
            }
            flash();
        }

        @Override
        public boolean isFinished() {
            return finished;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
            Component name = player == null
                    ? Component.translatable("commands.silently.scheduler.offline", playerId.toString())
                    : player.getDisplayName();
            lines.add(Component.translatable("commands.silently.scheduler.light_flicker", name, done, flashes));
        }

        private void flash() {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
            if (player == null || player.level() != level) {
                finished = true;
                return;
            }
            light = 10 + player.getRandom().nextInt(5);
            pos = LightSpots.placeNearby(level, player, light, 3.0, 9.0);
            done++;
            wait = 3 + player.getRandom().nextInt(4);
            if (pos == null && done >= flashes) {
                finished = true;
            }
        }

        private void clear() {
            if (pos != null) {
                LightSpots.remove(level, pos, light);
                pos = null;
            }
        }
    }
}
