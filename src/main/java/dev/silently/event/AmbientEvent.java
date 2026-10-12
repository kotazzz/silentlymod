package dev.silently.event;

import net.minecraft.server.level.ServerPlayer;

public interface AmbientEvent {
    String id();

    TriggerResult trigger(ServerPlayer player);

    default int ambientWeight() {
        return 4;
    }

    default boolean canAmbient(ServerPlayer player) {
        return true;
    }

    default int ambientCooldownTicks() {
        return 20 * 60 * 12;
    }
}
