package dev.silently.network;

import dev.silently.SilentlyMod;
import dev.silently.item.RenamedItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record HoverPayload(boolean hovering, int containerId, int slot) implements CustomPacketPayload {
    public static final Type<HoverPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SilentlyMod.MOD_ID, "hover"));
    public static final StreamCodec<RegistryFriendlyByteBuf, HoverPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            HoverPayload::hovering,
            ByteBufCodecs.VAR_INT,
            HoverPayload::containerId,
            ByteBufCodecs.VAR_INT,
            HoverPayload::slot,
            HoverPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(HoverPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                RenamedItems.setHover(player, payload.hovering(), payload.containerId(), payload.slot());
            }
        });
    }
}
