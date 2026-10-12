package dev.silently.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mixin(ClientPacketListener.class)
public interface ClientPacketListenerAccess {
    @Accessor("playerInfoMap")
    Map<UUID, PlayerInfo> silently$playerInfoMap();

    @Accessor("listedPlayers")
    Set<PlayerInfo> silently$listedPlayers();
}
