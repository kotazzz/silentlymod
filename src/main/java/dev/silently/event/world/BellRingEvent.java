package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.BlockSearch;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;

public final class BellRingEvent implements AmbientEvent {
    public static final String ID = "bell";
    public static final int RADIUS = 16;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 1;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 40;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        BlockPos pos = BlockSearch.nearest(
                player.serverLevel(),
                player.blockPosition(),
                RADIUS,
                state -> state.is(Blocks.BELL)
        );
        if (pos == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.bell.failure", RADIUS));
        }
        player.serverLevel().playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 1.0F);
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.bell.success",
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }
}
