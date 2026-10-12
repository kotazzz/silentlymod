package dev.silently.event.player;

import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class SwallowChatEvent implements AmbientEvent {
    public static final String ID = "swallow_chat";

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
        return 20 * 60 * 25;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        CurseQueue.arm(player, CurseKind.SWALLOW_CHAT);
        return TriggerResult.ok(Component.translatable("commands.silently.event.swallow_chat.success"));
    }
}
