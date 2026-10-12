package dev.silently.event;

import dev.silently.ambient.PhraseLists;
import dev.silently.network.TitlePayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class WindowTitleEvent implements AmbientEvent {
    public static final String ID = "title";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        String title = PhraseLists.windowTitle(player.getRandom());
        PacketDistributor.sendToPlayer(player, new TitlePayload(title));
        return TriggerResult.ok(Component.translatable("commands.silently.event.title.success", title));
    }
}
