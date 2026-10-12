package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.network.ClientCuePayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class DoubleTabEvent implements AmbientEvent {
    public static final String ID = "double_tab";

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
        return 20 * 60 * 20;
    }

    @Override
    public boolean canAmbient(ServerPlayer player) {
        return player.server.getPlayerCount() > 2;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ClientCuePayload("tab", ""));
        return TriggerResult.ok(Component.translatable("commands.silently.event.double_tab.success"));
    }
}
