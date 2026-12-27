package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.curse.CurseKind;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.EventParity;
import dev.silently.paper.event.TriggerResult;
import org.bukkit.entity.Player;

public final class NamelessContainerEvent implements AmbientEvent {
    public static final String ID = "nameless";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public EventParity parity() {
        return EventParity.DEGRADED;
    }

    @Override
    public TriggerResult trigger(Player player) {
        CurseQueue.arm(player, CurseKind.NAMELESS);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.nameless.success"));
    }
}