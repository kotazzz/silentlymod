package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class FrameRotateEvent implements AmbientEvent {
    public static final String ID = "frame";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 10;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        AABB box = player.getBoundingBox().inflate(20.0);
        List<ItemFrame> frames = player.serverLevel().getEntitiesOfClass(
                ItemFrame.class,
                box,
                frame -> !frame.getItem().isEmpty()
        );
        ItemFrame nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (ItemFrame frame : frames) {
            double distance = frame.distanceToSqr(player);
            if (distance < nearestDistance) {
                nearest = frame;
                nearestDistance = distance;
            }
        }
        if (nearest == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.frame.failure"));
        }
        int delta = player.getRandom().nextBoolean() ? 1 : -1;
        nearest.setRotation(Math.floorMod(nearest.getRotation() + delta, ItemFrame.NUM_ROTATIONS));
        nearest.hasImpulse = true;
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.frame.success",
                nearest.blockPosition().getX(),
                nearest.blockPosition().getY(),
                nearest.blockPosition().getZ()
        ));
    }
}
