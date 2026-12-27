package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.curse.CurseKind;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import org.bukkit.entity.Player;

public final class FragileToolEvent implements AmbientEvent {
    public static final String ID = "fragile";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 18;
    }

    @Override
    public TriggerResult trigger(Player player) {
        CurseQueue.arm(player, CurseKind.FRAGILE);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.fragile.success"));
    }
}