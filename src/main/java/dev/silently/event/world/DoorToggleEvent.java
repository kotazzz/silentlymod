package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.BlockSearch;
import dev.silently.world.WoodBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class DoorToggleEvent implements AmbientEvent {
    public static final String ID = "door";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        BlockPos pos = BlockSearch.nearest(player.serverLevel(), player.blockPosition(), 12, WoodBlocks::isWoodenPassage);
        if (pos == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.door.failure"));
        }
        BlockState state = player.serverLevel().getBlockState(pos);
        boolean open = !state.getValue(BlockStateProperties.OPEN);
        if (state.getBlock() instanceof DoorBlock) {
            toggleDoor(player, pos, state, open);
        } else if (state.getBlock() instanceof TrapDoorBlock) {
            player.serverLevel().setBlock(pos, state.setValue(TrapDoorBlock.OPEN, open), Block.UPDATE_ALL);
            player.serverLevel().playSound(
                    null,
                    pos,
                    WoodBlocks.trapdoor(state.getBlock(), open),
                    SoundSource.BLOCKS,
                    1.0F,
                    player.getRandom().nextFloat() * 0.1F + 0.9F
            );
        }
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.door.success",
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }

    private static void toggleDoor(ServerPlayer player, BlockPos pos, BlockState state, boolean open) {
        BlockPos lower = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
        BlockState lowerState = player.serverLevel().getBlockState(lower);
        if (lowerState.getBlock() == state.getBlock()) {
            player.serverLevel().setBlock(lower, lowerState.setValue(DoorBlock.OPEN, open), Block.UPDATE_ALL);
        }
        BlockPos upper = lower.above();
        BlockState upperState = player.serverLevel().getBlockState(upper);
        if (upperState.getBlock() == state.getBlock()) {
            player.serverLevel().setBlock(upper, upperState.setValue(DoorBlock.OPEN, open), Block.UPDATE_ALL);
        }
        player.serverLevel().playSound(
                null,
                lower,
                WoodBlocks.door(state.getBlock(), open),
                SoundSource.BLOCKS,
                1.0F,
                player.getRandom().nextFloat() * 0.1F + 0.9F
        );
    }
}
