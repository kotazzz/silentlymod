package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.EventParity;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.session.ActiveSession;
import dev.silently.paper.util.TabListReflection;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

public final class DoubleTabEvent implements AmbientEvent {
    public static final String ID = "double_tab";
    private static final int TICKS = 20;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 4;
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
        return Bukkit.getOnlinePlayers().size() > 2;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Logger logger = SilentlyPaperPlugin.get() == null ? Bukkit.getLogger() : SilentlyPaperPlugin.get().getLogger();
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.double_tab.success"),
                new DoubleTabSession(player.getUniqueId(), UUID.randomUUID(), player.getName(), logger)
        );
    }

    private static final class DoubleTabSession implements ActiveSession {
        private final UUID playerId;
        private final UUID fakeId;
        private final String displayName;
        private final Logger logger;
        private int ticks;
        private boolean added;

        private DoubleTabSession(UUID playerId, UUID fakeId, String displayName, Logger logger) {
            this.playerId = playerId;
            this.fakeId = fakeId;
            this.displayName = displayName;
            this.logger = logger;
        }

        @Override
        public String eventId() {
            return ID;
        }

        @Override
        public UUID playerId() {
            return playerId;
        }

        @Override
        public void onStart() {
            Player player = player();
            if (player == null) {
                return;
            }
            added = TabListReflection.sendFakeEntry(player, fakeId, displayName, logger);
            if (!added) {
                logger.warning("Silently double_tab: no packet sent (reflection unavailable)");
            }
        }

        @Override
        public void onStop() {
            if (!added) {
                return;
            }
            Player player = player();
            if (player == null) {
                return;
            }
            TabListReflection.removeEntry(player, fakeId, logger);
        }

        @Override
        public void tick() {
            ticks++;
        }

        @Override
        public boolean isFinished() {
            return ticks >= TICKS;
        }

        @Override
        public void appendStatus(List<Component> lines) {
        }

        private Player player() {
            Player player = Bukkit.getPlayer(playerId);
            return player != null && player.isOnline() ? player : null;
        }
    }
}