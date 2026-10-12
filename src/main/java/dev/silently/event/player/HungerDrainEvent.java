package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.session.ActiveSession;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;

import java.util.List;
import java.util.UUID;

public final class HungerDrainEvent implements AmbientEvent {
    public static final String ID = "hunger";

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
        return player.getFoodData().getFoodLevel() >= 3;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        if (player.getFoodData().getFoodLevel() <= 0) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.hunger.failure"));
        }
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.hunger.success"),
                new DrainSession(player)
        );
    }

    private static final class DrainSession implements ActiveSession {
        private final UUID playerId;
        private final ServerPlayer player;
        private int ticks;
        private int drained;

        private DrainSession(ServerPlayer player) {
            this.player = player;
            this.playerId = player.getUUID();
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
            drain();
        }

        @Override
        public void onStop() {
        }

        @Override
        public void tick() {
            ticks++;
            if ((ticks == 20 || ticks == 40) && drained < 3) {
                drain();
            }
        }

        @Override
        public boolean isFinished() {
            return drained >= 3 || ticks >= 40 || player.isRemoved();
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(Component.translatable("commands.silently.scheduler.hunger", player.getDisplayName(), 3 - drained));
        }

        private void drain() {
            FoodData food = player.getFoodData();
            int level = food.getFoodLevel();
            if (level <= 0) {
                drained = 3;
                return;
            }
            int next = level - 1;
            food.setFoodLevel(next);
            if (food.getSaturationLevel() > next) {
                food.setSaturation(next);
            }
            drained++;
        }
    }
}
