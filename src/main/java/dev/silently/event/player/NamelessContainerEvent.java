package dev.silently.event.player;

import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class NamelessContainerEvent implements AmbientEvent {
    public static final String ID = "nameless";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        CurseQueue.arm(player, CurseKind.NAMELESS);
        return TriggerResult.ok(Component.translatable("commands.silently.event.nameless.success"));
    }
}
