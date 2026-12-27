package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.inventory.FakeSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class EmptyHandEvent implements AmbientEvent {
    public static final String ID = "empty_hand";
    public static final int TICKS = 2;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 4;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 16;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        if (!FakeSlots.emptyHand(player, TICKS)) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.empty_hand.failure"));
        }
        return TriggerResult.ok(Component.translatable("commands.silently.event.empty_hand.success"));
    }
}
