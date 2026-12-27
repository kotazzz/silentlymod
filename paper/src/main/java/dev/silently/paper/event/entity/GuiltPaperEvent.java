package dev.silently.paper.event.entity;

import dev.silently.paper.PluginLang;
import dev.silently.paper.curse.CurseKind;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import org.bukkit.entity.Player;

public final class GuiltPaperEvent implements AmbientEvent {
    public static final String ID = "guilt";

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
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(Player player) {
        CurseQueue.arm(player, CurseKind.GUILT);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.guilt.success"));
    }
}