package dev.silently.session;

import dev.silently.item.RenamedItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class SessionTracker {
    private static final List<ActiveSession> sessions = new ArrayList<>();

    private SessionTracker() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(SessionTracker::onServerTick);
        NeoForge.EVENT_BUS.addListener(SessionTracker::onServerStopping);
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

    public static List<Component> status(MinecraftServer server) {
        List<Component> lines = new ArrayList<>();
        for (ActiveSession session : sessions) {
            session.appendStatus(lines);
        }
        RenamedItems.appendStatus(server, lines);
        dev.silently.curse.CurseQueue.appendStatus(server, lines);
        if (lines.isEmpty()) {
            lines.add(Component.translatable("commands.silently.scheduler.empty"));
            return lines;
        }
        lines.add(0, Component.translatable("commands.silently.scheduler.header"));
        return lines;
    }

    private static void onServerTick(ServerTickEvent.Post event) {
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

    private static void onServerStopping(ServerStoppingEvent event) {
        for (ActiveSession session : sessions) {
            session.onStop();
        }
        sessions.clear();
    }
}
