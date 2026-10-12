package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.network.ClientCuePayload;
import dev.silently.session.ActiveSession;
import dev.silently.world.PlaceSense;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.UUID;

public final class HiddenSkyEvent implements AmbientEvent {
    public static final String ID = "hidden_sky";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 5;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 30;
    }

    @Override
    public boolean canAmbient(ServerPlayer player) {
        return PlaceSense.underRoof(player) && !PlaceSense.lookingUp(player);
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.hidden_sky.success"),
                new SkySession(player)
        );
    }

    private static final class SkySession implements ActiveSession {
        private final UUID playerId;
        private final ServerPlayer bound;
        private final long startTick;
        private boolean hidden;
        private boolean seenOutside;
        private boolean stopped;

        private SkySession(ServerPlayer player) {
            this.bound = player;
            this.playerId = player.getUUID();
            this.startTick = player.serverLevel().getGameTime();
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
            tryHide();
        }

        @Override
        public void onStop() {
            if (hidden) {
                send(false);
            }
        }

        @Override
        public void tick() {
            if (stopped || bound.serverLevel().getGameTime() % 10 != 0) {
                return;
            }
            ServerPlayer player = player();
            if (player == null) {
                if (bound.serverLevel().getGameTime() > startTick + 20L * 60 * 10) {
                    stopped = true;
                }
                return;
            }
            boolean roof = PlaceSense.underRoof(player);
            boolean looking = PlaceSense.lookingUp(player);
            if (!roof) {
                seenOutside = true;
            }
            if (!hidden) {
                tryHide();
                return;
            }
            boolean expired = player.serverLevel().getGameTime() > startTick + 20L * 60 * 10;
            if (!looking && ((roof && seenOutside) || expired)) {
                stopped = true;
            }
        }

        @Override
        public boolean isFinished() {
            return stopped;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(Component.translatable("commands.silently.scheduler.hidden_sky", bound.getDisplayName()));
        }

        private void tryHide() {
            ServerPlayer player = player();
            if (player == null || hidden || PlaceSense.lookingUp(player) || !PlaceSense.underRoof(player)) {
                return;
            }
            hidden = true;
            send(true);
        }

        private void send(boolean hide) {
            ServerPlayer player = player();
            if (player == null) {
                return;
            }
            PacketDistributor.sendToPlayer(player, new ClientCuePayload("sky", hide ? "1" : "0"));
        }

        private ServerPlayer player() {
            if (bound.isRemoved()) {
                return bound.server.getPlayerList().getPlayer(playerId);
            }
            return bound;
        }
    }
}
