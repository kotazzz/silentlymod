package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;

import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.world.PlaceSense;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;

import java.util.concurrent.ThreadLocalRandom;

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
    public boolean canAmbient(Player player) {
        return PlaceSense.highAndBright(player) && animalsNearby(player) == 0;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Sound sound = switch (ThreadLocalRandom.current().nextInt(4)) {
            case 0 -> Sound.ENTITY_COW_AMBIENT;
            case 1 -> Sound.ENTITY_CHICKEN_AMBIENT;
            case 2 -> Sound.ENTITY_PIG_AMBIENT;
            default -> Sound.ENTITY_SHEEP_AMBIENT;
        };
        double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
        double distance = 8.0 + ThreadLocalRandom.current().nextDouble() * 6.0;
        Location at = player.getLocation().clone();
        at.add(Math.cos(angle) * distance, 0.0, Math.sin(angle) * distance);
        player.getWorld().playSound(at, sound, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.animal_sound.success"));
    }

    private static boolean isPastureAnimal(Entity entity) {
        return entity instanceof Cow || entity instanceof Chicken || entity instanceof Pig || entity instanceof Sheep;
    }

    private static int animalsNearby(Player player) {
        int count = 0;
        for (Entity entity : player.getNearbyEntities(24, 24, 24)) {
            if (isPastureAnimal(entity)) {
                count++;
            }
        }
        return count;
    }
}