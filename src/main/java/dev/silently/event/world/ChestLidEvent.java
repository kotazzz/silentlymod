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
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ChestLidEvent implements AmbientEvent {
    public static final String ID = "chest_lid";
    public static final int RADIUS = 12;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 3;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        BlockPos pos = BlockSearch.nearest(player.serverLevel(), player.blockPosition(), RADIUS, ChestLidEvent::closedChest);
        if (pos == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.chest_lid.failure", RADIUS));
        }
        if (ChestBlockEntity.getOpenCount(player.serverLevel(), pos) > 0) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.chest_lid.failure", RADIUS));
        }
        player.serverLevel().playSound(null, pos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F, 0.9F + player.getRandom().nextFloat() * 0.1F);
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.chest_lid.success",
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }

    private static boolean closedChest(BlockState state) {
        return state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST);
    }
}
