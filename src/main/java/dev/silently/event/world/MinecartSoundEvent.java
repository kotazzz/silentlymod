package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.BlockSearch;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.BaseRailBlock;

public final class MinecartSoundEvent implements AmbientEvent {
    public static final String ID = "minecart";
    public static final int RADIUS = 16;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 5;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        BlockPos pos = BlockSearch.nearest(
                player.serverLevel(),
                player.blockPosition(),
                RADIUS,
                BaseRailBlock::isRail
        );
        if (pos == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.minecart.failure", RADIUS));
        }
        player.serverLevel().playSound(null, pos, SoundEvents.MINECART_RIDING, SoundSource.NEUTRAL, 0.8F, 1.0F);
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.minecart.success",
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }
}
