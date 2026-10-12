package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.BlockSearch;
import dev.silently.world.WoodBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

public final class DoorSoundEvent implements AmbientEvent {
    public static final String ID = "door_sound";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 12;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 6;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        BlockPos pos = BlockSearch.nearest(player.serverLevel(), player.blockPosition(), 12, WoodBlocks::isWoodenPassage);
        if (pos == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.door_sound.failure"));
        }
        BlockState state = player.serverLevel().getBlockState(pos);
        boolean open = !state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
        SoundEvent sound = state.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock
                ? WoodBlocks.trapdoor(state.getBlock(), open)
                : WoodBlocks.door(state.getBlock(), open);
        player.serverLevel().playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, player.getRandom().nextFloat() * 0.1F + 0.9F);
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.door_sound.success",
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }
}
