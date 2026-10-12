package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.BlockSearch;
import dev.silently.world.WoodBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class SwitchSoundEvent implements AmbientEvent {
    public static final String ID = "switch_sound";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 11;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 6;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        BlockPos[] found = BlockSearch.nearestPair(
                player.serverLevel(),
                player.blockPosition(),
                16,
                WoodBlocks::isButton,
                WoodBlocks::isLever
        );
        BlockPos button = found[0];
        BlockPos lever = found[1];
        if (button == null && lever == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.switch_sound.failure"));
        }
        boolean useButton = button != null && (lever == null || player.getRandom().nextBoolean());
        if (useButton) {
            BlockState state = player.serverLevel().getBlockState(button);
            player.serverLevel().playSound(
                    null,
                    button,
                    WoodBlocks.buttonClick(state.getBlock()),
                    SoundSource.BLOCKS,
                    0.3F,
                    0.6F
            );
            return TriggerResult.ok(Component.translatable(
                    "commands.silently.event.switch_sound.success",
                    button.getX(),
                    button.getY(),
                    button.getZ()
            ));
        }
        BlockState state = player.serverLevel().getBlockState(lever);
        float pitch = state.getValue(LeverBlock.POWERED) ? 0.5F : 0.6F;
        player.serverLevel().playSound(null, lever, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, pitch);
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.switch_sound.success",
                lever.getX(),
                lever.getY(),
                lever.getZ()
        ));
    }
}
