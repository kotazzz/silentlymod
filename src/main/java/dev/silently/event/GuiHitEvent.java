package dev.silently.event;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class GuiHitEvent implements AmbientEvent {
    public static final String ID = "hit";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        GuiHit.force(player);
        return TriggerResult.ok(Component.translatable("commands.silently.event.hit.success", player.getDisplayName()));
    }
}
