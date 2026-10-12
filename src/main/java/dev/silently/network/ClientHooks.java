package dev.silently.network;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class ClientHooks {
    private static Consumer<String> title = ignored -> {
    };
    private static BiConsumer<String, String> cue = (ignored, alsoIgnored) -> {
    };

    private ClientHooks() {
    }

    public static void setTitleHandler(Consumer<String> handler) {
        title = handler;
    }

    public static void setCueHandler(BiConsumer<String, String> handler) {
        cue = handler;
    }

    public static void title(String value) {
        title.accept(value);
    }

    public static void cue(String id, String data) {
        cue.accept(id, data);
    }
}
