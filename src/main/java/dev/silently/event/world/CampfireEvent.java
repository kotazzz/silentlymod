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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class CampfireEvent implements AmbientEvent {
    public static final String ID = "campfire";
    public static final int RADIUS = 16;
    public static final int RELIGHT_TICKS = 20 * 6;
    public static final double NEARBY = 8.0;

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
        BlockPos pos = BlockSearch.nearest(level, player.blockPosition(), RADIUS, CampfireEvent::litCampfire);
        if (pos == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.campfire.failure", RADIUS));
        }
        if (anyoneNearby(level, pos) || TimedBlockSession.isTracked(level, pos)) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.campfire.failure", RADIUS));
        }
        BlockState original = level.getBlockState(pos);
        BlockState unlit = original.setValue(CampfireBlock.LIT, false);
        level.setBlock(pos, unlit, Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.0F);
        long end = level.getGameTime() + RELIGHT_TICKS;
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.campfire.success", pos.getX(), pos.getY(), pos.getZ()),
                new TimedBlockSession(
                        ID,
                        level,
                        player.getUUID(),
                        pos,
                        original,
                        unlit,
                        end,
                        true,
                        0.0,
                        false,
                        "commands.silently.scheduler.campfire"
                )
        );
    }

    private static boolean litCampfire(BlockState state) {
        return CampfireBlock.isLitCampfire(state);
    }

    private static boolean anyoneNearby(ServerLevel level, BlockPos pos) {
        AABB box = new AABB(pos).inflate(NEARBY);
        return !level.getEntitiesOfClass(Player.class, box, Player::isAlive).isEmpty();
    }
}
