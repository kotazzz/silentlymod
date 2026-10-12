package dev.silently.network;

import dev.silently.SilentlyMod;
import dev.silently.event.GuiHit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record InventoryOpenPayload() implements CustomPacketPayload {
    public static final Type<InventoryOpenPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SilentlyMod.MOD_ID, "inventory_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, InventoryOpenPayload> STREAM_CODEC = StreamCodec.unit(new InventoryOpenPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(InventoryOpenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                GuiHit.onInventoryOpened(player);
            }
        });
    }
}
