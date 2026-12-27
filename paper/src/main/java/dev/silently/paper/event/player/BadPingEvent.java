package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.EventParity;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.session.ActiveSession;
import dev.silently.paper.util.TabListReflection;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

public final class BadPingEvent implements AmbientEvent {
    public static final String ID = "bad_ping";
    public static final int TICKS = 20 * 8;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 2;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 30;
    }

    @Override
    public EventParity parity() {
        return EventParity.DEGRADED;
    }

    @Override
    public boolean canAmbient(Player player) {
        return !Bukkit.getOnlinePlayers().isEmpty();
    }

    @Override
    public TriggerResult trigger(Player player) {
        Logger logger = SilentlyPaperPlugin.get() == null ? Bukkit.getLogger() : SilentlyPaperPlugin.get().getLogger();
        if (!TabListReflection.sendLatency(player, player.getUniqueId(), player.getPing(), logger)) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.bad_ping.failure"));
        }
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.bad_ping.success"),
                new BadPingSession(player.getUniqueId(), logger)
        );
    }

    private static final class BadPingSession implements ActiveSession {
        private final UUID viewerId;
        private final Logger logger;
        private final Map<UUID, Integer> saved = new HashMap<>();
        private int ticks;

        private BadPingSession(UUID viewerId, Logger logger) {
            this.viewerId = viewerId;
            this.logger = logger;
        }

        @Override
        public String eventId() {
            return ID;
        }

        @Override
        public UUID playerId() {
            return viewerId;
        }

        @Override
        public void onStart() {
            apply(1000);
        }

        @Override
        public void onStop() {
            Player viewer = Bukkit.getPlayer(viewerId);
            if (viewer == null) {
                return;
            }
            for (Map.Entry<UUID, Integer> entry : saved.entrySet()) {
                TabListReflection.sendLatency(viewer, entry.getKey(), entry.getValue(), logger);
            }
        }

        @Override
        public void tick() {
            ticks++;
            apply(1000);
        }

        @Override
        public boolean isFinished() {
            return ticks >= TICKS;
        }

        @Override
        public void appendStatus(List<net.kyori.adventure.text.Component> lines) {
        }

        private void apply(int latency) {
            Player viewer = Bukkit.getPlayer(viewerId);
            if (viewer == null) {
                return;
            }
            for (Player online : Bukkit.getOnlinePlayers()) {
                saved.putIfAbsent(online.getUniqueId(), online.getPing());
                TabListReflection.sendLatency(viewer, online.getUniqueId(), latency, logger);
            }
        }
    }
}
