package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.EventParity;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.inventory.FakeSlots;
import org.bukkit.entity.Player;

public final class EmptyHandEvent implements AmbientEvent {
    public static final String ID = "empty_hand";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 4;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 16;
    }

    @Override
    public EventParity parity() {
        return EventParity.DEGRADED;
    }

    @Override
    public TriggerResult trigger(Player player) {
        if (!FakeSlots.emptyHand(player, 2)) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.empty_hand.failure"));
        }
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.empty_hand.success"));
    }
}
