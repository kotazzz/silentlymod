package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.network.ClientCuePayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

public final class LookNudgeEvent implements AmbientEvent {
    public static final String ID = "look_nudge";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 7;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        float magnitude = 10.0F + player.getRandom().nextFloat() * 10.0F;
        float angle = player.getRandom().nextFloat() * Mth.TWO_PI;
        float yaw = Mth.cos(angle) * magnitude;
        float pitch = Mth.sin(angle) * magnitude;
        PacketDistributor.sendToPlayer(player, new ClientCuePayload("look", yaw + "," + pitch));
        return TriggerResult.ok(Component.translatable("commands.silently.event.look_nudge.success"));
    }
}
