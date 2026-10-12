package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.world.PlaceSense;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class SilentHurtEvent implements AmbientEvent {
    public static final String ID = "silent_hurt";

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
        return 20 * 60 * 15;
    }

    @Override
    public boolean canAmbient(ServerPlayer player) {
        return PlaceSense.hungry(player) && player.getHealth() > 2.0F;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        if (player.getHealth() <= 2.0F) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.silent_hurt.failure"));
        }
        player.setHealth(player.getHealth() - 2.0F);
        return TriggerResult.ok(Component.translatable("commands.silently.event.silent_hurt.success"));
    }
}
