package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class DeathPuffEvent implements AmbientEvent {
    public static final String ID = "death_puff";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 9;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        double distance = 20.0 + player.getRandom().nextDouble() * 10.0;
        Vec3 point = eye.add(look.scale(distance));
        if (level.getChunkSource().getChunkNow(BlockPos.containing(point).getX() >> 4, BlockPos.containing(point).getZ() >> 4) == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.death_puff.failure"));
        }
        for (int step = 0; step < 8 && !level.getBlockState(BlockPos.containing(point)).isAir(); step++) {
            point = point.subtract(look);
            if (eye.distanceTo(point) < 18.0) {
                return TriggerResult.fail(Component.translatable("commands.silently.event.death_puff.failure"));
            }
        }
        level.sendParticles(player, ParticleTypes.POOF, false, point.x, point.y, point.z, 18, 0.35, 0.5, 0.35, 0.02);
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.death_puff.success",
                (int) point.x,
                (int) point.y,
                (int) point.z
        ));
    }
}
