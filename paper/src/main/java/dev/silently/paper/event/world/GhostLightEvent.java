package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.LightSpots;
import dev.silently.paper.session.ActiveSession;
import dev.silently.paper.world.PlaceSense;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class GhostLightEvent implements AmbientEvent {
    public static final String ID = "ghost_light";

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
        return PlaceSense.lowAndDark(player);
    }

    @Override
    public TriggerResult trigger(Player player) {
        World world = player.getWorld();
        int lightLevel = LightSpots.randomGhostLevel();
        Location placed = LightSpots.placeBehindLook(player, lightLevel);
        if (placed == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.ghost_light.failure"));
        }
        long end = world.getGameTime() + 20L * (30 + ThreadLocalRandom.current().nextInt(21));
        return TriggerResult.ok(
                PluginLang.translatableArgs(
                        "commands.silently.event.ghost_light.success",
                        lightLevel,
                        placed.getBlockX(),
                        placed.getBlockY(),
                        placed.getBlockZ()
                ),
                new GhostLightSession(world, player.getUniqueId(), placed.clone(), lightLevel, end)
        );
    }

    private static final class GhostLightSession implements ActiveSession {
        private final World world;
        private final UUID playerId;
        private final Location pos;
        private final int light;
        private final long endTick;

        private GhostLightSession(World world, UUID playerId, Location pos, int light, long endTick) {
            this.world = world;
            this.playerId = playerId;
            this.pos = pos;
            this.light = light;
            this.endTick = endTick;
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
        }

        @Override
        public void onStop() {
            LightSpots.remove(world, pos, light);
        }

        @Override
        public boolean isFinished() {
            return world.getGameTime() >= endTick;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(PluginLang.translatableArgs(
                    "commands.silently.scheduler.ghost_light",
                    playerName(),
                    pos.getBlockX(),
                    pos.getBlockY(),
                    pos.getBlockZ()
            ));
        }

        private Component playerName() {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null) {
                return PluginLang.translatableArgs("commands.silently.scheduler.offline", playerId.toString());
            }
            return player.displayName();
        }
    }
}
