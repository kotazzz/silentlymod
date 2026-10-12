package dev.silently.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class SilentlyPayloads {
    private SilentlyPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("2");
        registrar.playToServer(HoverPayload.TYPE, HoverPayload.STREAM_CODEC, HoverPayload::handle);
        registrar.playToServer(InventoryOpenPayload.TYPE, InventoryOpenPayload.STREAM_CODEC, InventoryOpenPayload::handle);
        registrar.playToServer(ChatRedirectPayload.TYPE, ChatRedirectPayload.STREAM_CODEC, ChatRedirectPayload::handle);
        registrar.playToClient(TitlePayload.TYPE, TitlePayload.STREAM_CODEC, TitlePayload::handle);
        registrar.playToClient(ClientCuePayload.TYPE, ClientCuePayload.STREAM_CODEC, ClientCuePayload::handle);
    }
}
