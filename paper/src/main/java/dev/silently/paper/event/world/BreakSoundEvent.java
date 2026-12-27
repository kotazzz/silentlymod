package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;

import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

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
    public TriggerResult trigger(Player player) {
        Sound sound = switch (ThreadLocalRandom.current().nextInt(4)) {
            case 0 -> Sound.BLOCK_GRASS_BREAK;
            case 1 -> Sound.BLOCK_STONE_BREAK;
            case 2 -> Sound.BLOCK_WOOD_BREAK;
            default -> Sound.BLOCK_WOOL_BREAK;
        };
        double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
        double distance = 4.0 + ThreadLocalRandom.current().nextDouble() * 4.0;
        Location at = player.getLocation().clone().add(
                Math.cos(angle) * distance,
                0.0,
                Math.sin(angle) * distance
        );
        player.getWorld().playSound(at, sound, 1.0f, 0.8f);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.break_sound.success"));
    }
}