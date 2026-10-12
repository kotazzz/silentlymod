package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class BreakSoundEvent implements AmbientEvent {
    public static final String ID = "break_sound";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 14;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 6;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        SoundEvent sound = switch (player.getRandom().nextInt(4)) {
            case 0 -> breakSound(player, Blocks.DIRT);
            case 1 -> breakSound(player, Blocks.STONE);
            case 2 -> breakSound(player, Blocks.OAK_PLANKS);
            default -> breakSound(player, Blocks.WHITE_WOOL);
        };
        double angle = player.getRandom().nextDouble() * Mth.TWO_PI;
        double distance = 4.0 + player.getRandom().nextDouble() * 4.0;
        BlockPos pos = BlockPos.containing(
                player.getX() + Math.cos(angle) * distance,
                player.getY(),
                player.getZ() + Math.sin(angle) * distance
        );
        player.serverLevel().playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 0.8F);
        return TriggerResult.ok(Component.translatable("commands.silently.event.break_sound.success"));
    }

    private static SoundEvent breakSound(ServerPlayer player, Block block) {
        return block.defaultBlockState().getSoundType(player.serverLevel(), player.blockPosition(), player).getBreakSound();
    }
}
