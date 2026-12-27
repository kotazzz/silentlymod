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

public final class ComposterSoundEvent implements AmbientEvent {
    public static final String ID = "composter";
    public static final int RADIUS = 12;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        BlockPos pos = BlockSearch.nearest(
                player.serverLevel(),
                player.blockPosition(),
                RADIUS,
                state -> state.is(Blocks.COMPOSTER)
        );
        if (pos == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.composter.failure", RADIUS));
        }
        player.serverLevel().playSound(
                null,
                pos,
                SoundEvents.COMPOSTER_FILL_SUCCESS,
                SoundSource.BLOCKS,
                1.0F,
                0.9F + player.getRandom().nextFloat() * 0.1F
        );
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.composter.success",
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }
}
