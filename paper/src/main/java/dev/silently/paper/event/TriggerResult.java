package dev.silently.paper.event;

import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import java.util.Optional;

public record TriggerResult(boolean success, Component message, Optional<ActiveSession> session) {
    public static TriggerResult ok(Component message) {
        return new TriggerResult(true, message, Optional.empty());
    }

    public static TriggerResult ok(Component message, ActiveSession session) {
        return new TriggerResult(true, message, Optional.of(session));
    }

    public static TriggerResult fail(Component message) {
        return new TriggerResult(false, message, Optional.empty());
    }
}