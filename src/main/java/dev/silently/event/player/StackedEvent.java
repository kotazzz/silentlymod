package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.inventory.FakeSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class StackedEvent implements AmbientEvent {
    public static final String ID = "stacked";
    public static final int TICKS = 1;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 3;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        if (!FakeSlots.stacked(player, TICKS)) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.stacked.failure"));
        }
        return TriggerResult.ok(Component.translatable("commands.silently.event.stacked.success"));
    }
}
