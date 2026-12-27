package dev.silently.paper.event;

import dev.silently.paper.PluginLang;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

public final class WindowTitleEvent implements AmbientEvent {
    public static final String ID = "title";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public EventParity parity() {
        return EventParity.UNSUPPORTED;
    }

    @Override
    public TriggerResult trigger(Player player) {
        return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.title.unsupported"));
    }
}