package dev.silently.paper.e2e;

import org.bukkit.Bukkit;
/** One offline player for headless E2E tests. */
public final class E2eSession {
    private static volatile Object bot;
    private static volatile Object connection;
    private static volatile boolean spawned;

    private E2eSession() {
    }

    static void remember(Object nextBot, Object nextConnection) {
        bot = nextBot;
        connection = nextConnection;
        spawned = true;
    }

    public static void spawn(String name) {
        if (name == null || name.isBlank() || spawned) {
            return;
        }
        try {
            NmsE2e.spawnTester(name);
            Bukkit.getLogger().info("Silently headless test player joined as " + name);
        } catch (RuntimeException exception) {
            Bukkit.getLogger().warning("Silently could not join the headless test player: " + exception.getMessage());
        }
    }

    public static void tick() {
        if (bot != null) {
            NmsE2e.tickTester(bot, connection);
        }
    }

    public static void remove() {
        Object current = bot;
        bot = null;
        connection = null;
        spawned = false;
        NmsE2e.removeTester(current);
    }
}