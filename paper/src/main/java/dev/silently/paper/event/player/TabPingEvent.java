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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

public final class TabPingEvent implements AmbientEvent {
    public static final String ID = "tab_ping";
    public static final int TICKS = 20;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 3;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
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
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        if (online.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.tab_ping.failure"));
        }
        Player target = online.get(ThreadLocalRandom.current().nextInt(online.size()));
        Logger logger = SilentlyPaperPlugin.get() == null ? Bukkit.getLogger() : SilentlyPaperPlugin.get().getLogger();
        if (!TabListReflection.sendLatency(player, target.getUniqueId(), target.getPing(), logger)) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.tab_ping.failure"));
        }
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.tab_ping.success"),
                new TabPingSession(player.getUniqueId(), target.getUniqueId(), target.getPing(), logger)
        );
    }

    private static final class TabPingSession implements ActiveSession {
        private final UUID viewerId;
        private final UUID targetId;
        private final int saved;
        private final Logger logger;
        private int ticks;
        private boolean applied;

        private TabPingSession(UUID viewerId, UUID targetId, int saved, Logger logger) {
            this.viewerId = viewerId;
            this.targetId = targetId;
            this.saved = saved;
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
            Player viewer = Bukkit.getPlayer(viewerId);
            if (viewer != null) {
                applied = TabListReflection.sendLatency(viewer, targetId, -1, logger);
            }
        }

        @Override
        public void onStop() {
            Player viewer = Bukkit.getPlayer(viewerId);
            if (viewer != null && applied) {
                TabListReflection.sendLatency(viewer, targetId, saved, logger);
            }
        }

        @Override
        public void tick() {
            ticks++;
            Player viewer = Bukkit.getPlayer(viewerId);
            if (viewer != null && applied) {
                TabListReflection.sendLatency(viewer, targetId, -1, logger);
            }
        }

        @Override
        public boolean isFinished() {
            return ticks >= TICKS;
        }

        @Override
        public void appendStatus(List<net.kyori.adventure.text.Component> lines) {
        }
    }
}
