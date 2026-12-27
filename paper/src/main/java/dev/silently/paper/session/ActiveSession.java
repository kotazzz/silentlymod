package dev.silently.paper.session;

import net.kyori.adventure.text.Component;
import java.util.List;
import java.util.UUID;

public interface ActiveSession {
    String eventId();

    UUID playerId();

    void onStart();

    void onStop();

    default void tick() {
    }

    default boolean replacesPrevious() {
        return true;
    }

    boolean isFinished();

    void appendStatus(List<Component> lines);
}