package dev.silently.paper.event;

import org.bukkit.entity.Player;

public interface AmbientEvent {
    String id();

    TriggerResult trigger(Player player);

    default int ambientWeight() {
        return 4;
    }

    default boolean canAmbient(Player player) {
        return true;
    }

    default int ambientCooldownTicks() {
        return 20 * 60 * 12;
    }

    default EventParity parity() {
        return EventParity.FULL;
    }
}