package dev.silently.event.player;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.world.PlaceSense;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.phys.AABB;

public final class PhantomAnimalEvent implements AmbientEvent {
    public static final String ID = "animal_sound";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 10;
    }

    @Override
    public boolean canAmbient(ServerPlayer player) {
        return PlaceSense.highAndBright(player) && animalsNearby(player) == 0;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        SoundEvent sound = switch (player.getRandom().nextInt(4)) {
            case 0 -> SoundEvents.COW_AMBIENT;
            case 1 -> SoundEvents.CHICKEN_AMBIENT;
            case 2 -> SoundEvents.PIG_AMBIENT;
            default -> SoundEvents.SHEEP_AMBIENT;
        };
        double angle = player.getRandom().nextDouble() * Mth.TWO_PI;
        double distance = 8.0 + player.getRandom().nextDouble() * 6.0;
        BlockPos pos = BlockPos.containing(
                player.getX() + Math.cos(angle) * distance,
                player.getY(),
                player.getZ() + Math.sin(angle) * distance
        );
        player.serverLevel().playSound(null, pos, sound, SoundSource.NEUTRAL, 1.0F, 1.0F);
        return TriggerResult.ok(Component.translatable("commands.silently.event.animal_sound.success"));
    }

    private static boolean isPastureAnimal(Entity entity) {
        return entity instanceof Cow || entity instanceof Chicken || entity instanceof Pig || entity instanceof Sheep;
    }

    private static int animalsNearby(ServerPlayer player) {
        AABB box = player.getBoundingBox().inflate(24.0);
        return player.serverLevel().getEntitiesOfClass(Entity.class, box, PhantomAnimalEvent::isPastureAnimal).size();
    }
}
