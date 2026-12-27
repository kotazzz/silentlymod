package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;

public final class VillagerHmmEvent implements AmbientEvent {
    public static final String ID = "villager_hmm";
    public static final int RADIUS = 24;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 2;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 35;
    }

    @Override
    public boolean canAmbient(ServerPlayer player) {
        return villagersNearby(player) == 0;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        double angle = player.getRandom().nextDouble() * Mth.TWO_PI;
        double distance = 6.0 + player.getRandom().nextDouble() * 6.0;
        BlockPos pos = BlockPos.containing(
                player.getX() + Math.cos(angle) * distance,
                player.getY(),
                player.getZ() + Math.sin(angle) * distance
        );
        player.serverLevel().playSound(null, pos, SoundEvents.VILLAGER_AMBIENT, SoundSource.NEUTRAL, 1.0F, 1.0F);
        return TriggerResult.ok(Component.translatable("commands.silently.event.villager_hmm.success"));
    }

    private static int villagersNearby(ServerPlayer player) {
        AABB box = player.getBoundingBox().inflate(RADIUS);
        return player.serverLevel().getEntitiesOfClass(Villager.class, box, Villager::isAlive).size();
    }
}
