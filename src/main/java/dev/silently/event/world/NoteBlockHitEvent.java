package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class NoteBlockHitEvent implements AmbientEvent {
    public static final String ID = "note_block";
    public static final int RADIUS = 16;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 1;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 40;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        BlockPos pos = findIndoor(player);
        if (pos == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.note_block.failure", RADIUS));
        }
        BlockState state = player.serverLevel().getBlockState(pos);
        player.serverLevel().playSound(
                null,
                pos,
                state.getValue(NoteBlock.INSTRUMENT).getSoundEvent().value(),
                SoundSource.RECORDS,
                3.0F,
                NoteBlock.getPitchFromNote(state.getValue(NoteBlock.NOTE))
        );
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.note_block.success",
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }

    static BlockPos findIndoor(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        int radiusSqr = RADIUS * RADIUS;
        BlockPos best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (level.getChunkSource().getChunkNow((origin.getX() + dx) >> 4, (origin.getZ() + dz) >> 4) == null) {
                    continue;
                }
                for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                    int distance = dx * dx + dy * dy + dz * dz;
                    if (distance == 0 || distance > radiusSqr || distance >= bestDistance) {
                        continue;
                    }
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!level.getBlockState(pos).is(Blocks.NOTE_BLOCK) || level.canSeeSky(pos.above())) {
                        continue;
                    }
                    best = pos.immutable();
                    bestDistance = distance;
                }
            }
        }
        return best;
    }
}
