package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;

import dev.silently.paper.curse.CurseKind;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

public final class BedWatchedEvent implements AmbientEvent {
    public static final String ID = "bed";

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
        CurseQueue.arm(player, CurseKind.BED);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.bed.success"));
    }
}