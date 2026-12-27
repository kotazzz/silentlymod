package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;

import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.concurrent.ThreadLocalRandom;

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
    public TriggerResult trigger(Player player) {
        Location eye = player.getEyeLocation();
        Vector look = eye.getDirection().normalize();
        double distance = 20.0 + ThreadLocalRandom.current().nextDouble() * 10.0;
        Vector point = eye.toVector().clone().add(look.clone().multiply(distance));
        int chunkX = point.getBlockX() >> 4;
        int chunkZ = point.getBlockZ() >> 4;
        if (!player.getWorld().isChunkLoaded(chunkX, chunkZ)) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.death_puff.failure"));
        }
        Location probe = point.toLocation(player.getWorld());
        for (int step = 0; step < 8 && !player.getWorld().getBlockAt(probe).getType().isAir(); step++) {
            point.subtract(look);
            probe = point.toLocation(player.getWorld());
            if (eye.toVector().distance(point) < 18.0) {
                return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.death_puff.failure"));
            }
        }
        player.spawnParticle(
                Particle.POOF,
                point.getX(),
                point.getY(),
                point.getZ(),
                18,
                0.35,
                0.5,
                0.35,
                0.02
        );
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.death_puff.success",
                point.getBlockX(),
                point.getBlockY(),
                point.getBlockZ()
        ));
    }
}