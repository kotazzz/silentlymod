package dev.silently.event;

import dev.silently.query.NearbySigns;
import dev.silently.query.SignTexts;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.SignBlockEntity;

public final class SignQuestionEvent implements AmbientEvent {
    public static final String ID = "sign";
    public static final int RADIUS = 32;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        SignBlockEntity sign = NearbySigns.findWithText(level, player.blockPosition(), RADIUS, player.getRandom());
        if (sign == null || !SignTexts.replaceRandom(sign, player.getRandom())) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.sign.failure", RADIUS));
        }
        BlockPos pos = sign.getBlockPos();
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.sign.success",
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }
}
