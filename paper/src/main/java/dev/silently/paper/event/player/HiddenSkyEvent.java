package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.EventParity;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.world.PlaceSense;
import org.bukkit.entity.Player;

public final class HiddenSkyEvent implements AmbientEvent {
    public static final String ID = "hidden_sky";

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
        return 20 * 60 * 30;
    }

    @Override
    public EventParity parity() {
        return EventParity.UNSUPPORTED;
    }

    @Override
    public boolean canAmbient(Player player) {
        return PlaceSense.underRoof(player) && !PlaceSense.lookingUp(player);
    }

    @Override
    public TriggerResult trigger(Player player) {
        return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.hidden_sky.unsupported"));
    }
}