package dev.silently.network;

import dev.silently.SilentlyMod;
import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.player.FakeCommandEvent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ChatRedirectPayload(String text) implements CustomPacketPayload {
    public static final Type<ChatRedirectPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SilentlyMod.MOD_ID, "chat_redirect"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChatRedirectPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            ChatRedirectPayload::text,
            ChatRedirectPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChatRedirectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!CurseQueue.has(player, CurseKind.FAKE_COMMAND)) {
                return;
            }
            CurseQueue.clear(player, CurseKind.FAKE_COMMAND);
            FakeCommandEvent.reply(player, payload.text());
        });
    }
}
