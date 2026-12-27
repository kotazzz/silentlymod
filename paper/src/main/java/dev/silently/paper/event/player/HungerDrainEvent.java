package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public final class HungerDrainEvent implements AmbientEvent {
    public static final String ID = "hunger";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 7;
    }

    @Override
    public boolean canAmbient(Player player) {
        return player.getFoodLevel() >= 3;
    }

    @Override
    public TriggerResult trigger(Player player) {
        if (player.getFoodLevel() <= 0) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.hunger.failure"));
        }
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.hunger.success"),
                new DrainSession(player.getUniqueId())
        );
    }

    private static final class DrainSession implements ActiveSession {
        private final UUID playerId;
        private int ticks;
        private int drained;

        private DrainSession(UUID playerId) {
            this.playerId = playerId;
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
            drain();
        }

        @Override
        public void onStop() {
        }

        @Override
        public void tick() {
            ticks++;
            if ((ticks == 20 || ticks == 40) && drained < 3) {
                drain();
            }
        }

        @Override
        public boolean isFinished() {
            Player player = Bukkit.getPlayer(playerId);
            return drained >= 3 || ticks >= 40 || player == null || !player.isOnline();
        }

        @Override
        public void appendStatus(List<Component> lines) {
            Player player = Bukkit.getPlayer(playerId);
            Component name = player == null
                    ? PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString())
                    : player.displayName();
            lines.add(PluginLang.translatableArgs("commands.silently.scheduler.hunger", name, 3 - drained));
        }

        private void drain() {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null) {
                drained = 3;
                return;
            }
            int level = player.getFoodLevel();
            if (level <= 0) {
                drained = 3;
                return;
            }
            int next = level - 1;
            player.setFoodLevel(next);
            if (player.getSaturation() > next) {
                player.setSaturation(next);
            }
            drained++;
        }
    }
}