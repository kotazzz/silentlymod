package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.BlockSearch;
import dev.silently.session.TimedBlockSession;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class CandleDimEvent implements AmbientEvent {
    public static final String ID = "candle_dim";
    public static final int RADIUS = 12;
    public static final int DIM_TICKS = 20 * 5;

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
        ServerLevel level = player.serverLevel();
        BlockPos pos = BlockSearch.nearest(level, player.blockPosition(), RADIUS, CandleDimEvent::litCandle);
        if (pos == null || TimedBlockSession.isTracked(level, pos)) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.candle_dim.failure", RADIUS));
        }
        BlockState original = level.getBlockState(pos);
        BlockState unlit = original.setValue(AbstractCandleBlock.LIT, false);
        level.setBlock(pos, unlit, Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 1.0F);
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.candle_dim.success", pos.getX(), pos.getY(), pos.getZ()),
                new TimedBlockSession(
                        ID,
                        level,
                        player.getUUID(),
                        pos,
                        original,
                        unlit,
                        level.getGameTime() + DIM_TICKS,
                        true,
                        0.0,
                        false,
                        "commands.silently.scheduler.candle_dim"
                )
        );
    }

    private static boolean litCandle(BlockState state) {
        return state.getBlock() instanceof CandleBlock && AbstractCandleBlock.isLit(state);
    }
}
