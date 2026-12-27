package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.network.ClientCuePayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class TabPingEvent implements AmbientEvent {
    public static final String ID = "tab_ping";
    public static final int TICKS = 20;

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
    public boolean canAmbient(ServerPlayer player) {
        return player.server.getPlayerCount() >= 1;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ClientCuePayload("tab_ping", Integer.toString(TICKS)));
        return TriggerResult.ok(Component.translatable("commands.silently.event.tab_ping.success"));
    }
}
