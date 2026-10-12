package dev.silently.network;

import dev.silently.SilentlyMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TitlePayload(String title) implements CustomPacketPayload {
    public static final Type<TitlePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SilentlyMod.MOD_ID, "title"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TitlePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            TitlePayload::title,
            TitlePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TitlePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientHooks.title(payload.title()));
    }
}
