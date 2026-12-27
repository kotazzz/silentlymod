package dev.silently.paper.session;

import dev.silently.paper.PluginLang;

import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.item.RenamedItems;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Server;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class SessionTracker {
    private static final List<ActiveSession> sessions = new ArrayList<>();

    private SessionTracker() {
    }

    public static void start(ActiveSession session) {
        if (session.replacesPrevious()) {
            Iterator<ActiveSession> iterator = sessions.iterator();
            while (iterator.hasNext()) {
                ActiveSession existing = iterator.next();
                if (existing.eventId().equals(session.eventId()) && existing.playerId().equals(session.playerId())) {
                    existing.onStop();
                    iterator.remove();
                }
            }
        }
        sessions.add(session);
        session.onStart();
    }

    public static void tick() {
        if (sessions.isEmpty()) {
            return;
        }
        Iterator<ActiveSession> iterator = sessions.iterator();
        while (iterator.hasNext()) {
            ActiveSession session = iterator.next();
            session.tick();
            if (session.isFinished()) {
                session.onStop();
                iterator.remove();
            }
        }
    }

    public static void stopAll() {
        for (ActiveSession session : sessions) {
            session.onStop();
        }
        sessions.clear();
    }

    public static List<Component> status(Server server) {
        List<Component> lines = new ArrayList<>();
        for (ActiveSession session : sessions) {
            session.appendStatus(lines);
        }
        RenamedItems.appendStatus(server, lines);
        CurseQueue.appendStatus(server, lines);
        if (lines.isEmpty()) {
            lines.add(PluginLang.translatableArgs("commands.silently.scheduler.empty"));
            return lines;
        }
        lines.add(0, PluginLang.translatableArgs("commands.silently.scheduler.header"));
        return lines;
    }
}