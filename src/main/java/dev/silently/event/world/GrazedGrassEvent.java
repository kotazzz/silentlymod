package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.BlockSearch;
import dev.silently.world.PlaceSense;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class GrazedGrassEvent implements AmbientEvent {
    public static final String ID = "grazed";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public boolean canAmbient(ServerPlayer player) {
        if (!PlaceSense.walking(player)) {
            return false;
        }
        BlockState below = player.serverLevel().getBlockState(player.blockPosition().below());
        return below.is(Blocks.DIRT)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.DIRT_PATH)
                || below.is(Blocks.PODZOL)
                || below.is(Blocks.MYCELIUM)
                || below.is(Blocks.ROOTED_DIRT)
                || below.is(Blocks.COARSE_DIRT);
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        BlockPos grass = BlockSearch.nearest(
                player.serverLevel(),
                player.blockPosition(),
                4,
                state -> state.is(Blocks.GRASS_BLOCK)
        );
        if (grass == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.grazed.failure"));
        }
        BlockPos above = grass.above();
        BlockState plant = player.serverLevel().getBlockState(above);
        if (plant.is(Blocks.SHORT_GRASS)) {
            player.serverLevel().destroyBlock(above, false);
        } else if (plant.is(Blocks.TALL_GRASS)) {
            BlockPos lower = plant.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER ? above : above.below();
            player.serverLevel().destroyBlock(lower, false);
            if (player.serverLevel().getBlockState(lower.above()).is(Blocks.TALL_GRASS)) {
                player.serverLevel().destroyBlock(lower.above(), false);
            }
        }
        BlockState eaten = player.serverLevel().getBlockState(grass);
        player.serverLevel().levelEvent(2001, grass, Block.getId(eaten));
        player.serverLevel().setBlock(grass, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.grazed.success",
                grass.getX(),
                grass.getY(),
                grass.getZ()
        ));
    }
}
