package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;

import java.util.concurrent.ThreadLocalRandom;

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
    public boolean canAmbient(Player player) {
        for (Entity entity : player.getNearbyEntities(RADIUS, RADIUS, RADIUS)) {
            if (entity instanceof Villager) {
                return false;
            }
        }
        return true;
    }

    @Override
    public TriggerResult trigger(Player player) {
        double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
        double distance = 6.0 + ThreadLocalRandom.current().nextDouble() * 6.0;
        Location at = player.getLocation().clone();
        at.add(Math.cos(angle) * distance, 0.0, Math.sin(angle) * distance);
        player.getWorld().playSound(at, Sound.ENTITY_VILLAGER_AMBIENT, SoundCategory.NEUTRAL, 1.0f, 1.0f);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.villager_hmm.success"));
    }
}
