package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.LecternPages;
import dev.silently.query.NearbyBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.LecternBlockEntity;

public final class LecternTurnEvent implements AmbientEvent {
    public static final String ID = "lectern";
    public static final int RADIUS = 16;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 4;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LecternBlockEntity lectern = NearbyBlockEntities.findNearest(
                level,
                player.blockPosition(),
                RADIUS,
                LecternBlockEntity.class,
                LecternPages::canAdvance
        );
        if (lectern == null || !LecternPages.advance(lectern)) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.lectern.failure", RADIUS));
        }
        BlockPos pos = lectern.getBlockPos();
        level.sendBlockUpdated(pos, lectern.getBlockState(), lectern.getBlockState(), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 1.0F);
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.lectern.success",
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }
}
