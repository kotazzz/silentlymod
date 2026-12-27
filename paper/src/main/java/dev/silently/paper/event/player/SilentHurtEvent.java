package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;

import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.world.PlaceSense;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

public final class SilentHurtEvent implements AmbientEvent {
    public static final String ID = "silent_hurt";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 5;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 15;
    }

    @Override
    public boolean canAmbient(Player player) {
        return PlaceSense.hungry(player) && player.getHealth() > 2.0;
    }

    @Override
    public TriggerResult trigger(Player player) {
        if (player.getHealth() <= 2.0) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.silent_hurt.failure"));
        }
        player.setHealth(player.getHealth() - 2.0);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.silent_hurt.success"));
    }
}