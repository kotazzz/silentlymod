package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;

import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import net.kyori.adventure.text.Component;
import org.bukkit.Rotation;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class FrameRotateEvent implements AmbientEvent {
    public static final String ID = "frame";
    private static final double RADIUS = 20.0;
    private static final Rotation[] ROTATIONS = Rotation.values();

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 10;
    }

    @Override
    public TriggerResult trigger(Player player) {
        ItemFrame nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Entity entity : player.getNearbyEntities(RADIUS, RADIUS, RADIUS)) {
            if (!(entity instanceof ItemFrame frame)) {
                continue;
            }
            if (!frame.getItem().getType().isAir()) {
                double distance = frame.getLocation().distanceSquared(player.getLocation());
                if (distance < nearestDistance) {
                    nearest = frame;
                    nearestDistance = distance;
                }
            }
        }
        if (nearest == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.frame.failure"));
        }
        int delta = ThreadLocalRandom.current().nextBoolean() ? 1 : -1;
        int next = Math.floorMod(nearest.getRotation().ordinal() + delta, ROTATIONS.length);
        nearest.setRotation(ROTATIONS[next]);
        var pos = nearest.getLocation();
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.frame.success",
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }
}