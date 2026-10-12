package dev.silently.event.player;

import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class FragileToolEvent implements AmbientEvent {
    public static final String ID = "fragile";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 18;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        CurseQueue.arm(player, CurseKind.FRAGILE);
        return TriggerResult.ok(Component.translatable("commands.silently.event.fragile.success"));
    }
}
