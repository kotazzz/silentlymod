package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.LightSpots;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class LightFlickerEvent implements AmbientEvent {
    public static final String ID = "light_flicker";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public TriggerResult trigger(Player player) {
        int flashes = 1 + ThreadLocalRandom.current().nextInt(4);
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.light_flicker.success", flashes),
                new FlickerSession(player.getWorld(), player.getUniqueId(), flashes)
        );
    }

    private static final class FlickerSession implements ActiveSession {
        private final World world;
        private final UUID playerId;
        private final int flashes;
        private int done;
        private int wait;
        private Location pos;
        private int light;
        private boolean finished;

        private FlickerSession(World world, UUID playerId, int flashes) {
            this.world = world;
            this.playerId = playerId;
            this.flashes = flashes;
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
            flash();
        }

        @Override
        public void onStop() {
            clear();
        }

        @Override
        public void tick() {
            if (finished) {
                return;
            }
            if (pos != null) {
                wait--;
                if (wait <= 0) {
                    clear();
                    wait = 4 + ThreadLocalRandom.current().nextInt(5);
                }
                return;
            }
            wait--;
            if (wait > 0) {
                return;
            }
            if (done >= flashes) {
                finished = true;
                return;
            }
            flash();
        }

        @Override
        public boolean isFinished() {
            return finished;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            Player player = Bukkit.getPlayer(playerId);
            Component name = player == null
                    ? PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString())
                    : player.displayName();
            lines.add(PluginLang.translatableArgs("commands.silently.scheduler.light_flicker", name, done, flashes));
        }

        private void flash() {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null || player.getWorld() != world) {
                finished = true;
                return;
            }
            light = 10 + ThreadLocalRandom.current().nextInt(5);
            pos = LightSpots.placeNearby(player, light, 3.0, 9.0);
            done++;
            wait = 3 + ThreadLocalRandom.current().nextInt(4);
            if (pos == null && done >= flashes) {
                finished = true;
            }
        }

        private void clear() {
            if (pos != null) {
                LightSpots.remove(world, pos, light);
                pos = null;
            }
        }
    }
}
