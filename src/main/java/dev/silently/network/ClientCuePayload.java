package dev.silently.network;

import dev.silently.SilentlyMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientCuePayload(String cue, String data) implements CustomPacketPayload {
    public static final Type<ClientCuePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SilentlyMod.MOD_ID, "cue"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientCuePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            ClientCuePayload::cue,
            ByteBufCodecs.STRING_UTF8,
            ClientCuePayload::data,
            ClientCuePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientCuePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientHooks.cue(payload.cue(), payload.data()));
    }
}
