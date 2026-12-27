package dev.silently.paper.ambient;

import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.config.PluginConfig;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.AmbientEvents;
import dev.silently.paper.event.TriggerResult;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class AmbientDirector {
    private static final List<AmbientEvent> pool = new ArrayList<>();
    private static final Map<UUID, Long> nextRoll = new HashMap<>();
    private static final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();
    private static int cursor;

    private AmbientDirector() {
    }

    public static void clear() {
        nextRoll.clear();
        cooldowns.clear();
        pool.clear();
        cursor = 0;
    }

    public static boolean roll(Player player) {
        return roll(player, false);
    }

    public static boolean forceRoll(Player player) {
        return roll(player, true);
    }

    /** Called once every server tick from the plugin scheduler; respects check-interval. */
    public static void onTick() {
        PluginConfig config = config();
        if (config == null || !config.ambientEnabled()) {
            return;
        }
        int interval = Math.max(1, config.checkIntervalTicks());
        if (Bukkit.getCurrentTick() % interval != 0) {
            return;
        }
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        if (players.isEmpty()) {
            return;
        }
        cursor = (cursor + 1) % players.size();
        roll(players.get(cursor), false);
    }

    /** @deprecated use {@link #onTick()} */
    @Deprecated
    public static void onTwentyTick() {
        onTick();
    }

    public static void forget(UUID playerId) {
        nextRoll.remove(playerId);
        cooldowns.remove(playerId);
    }

    private static boolean roll(Player player, boolean forced) {
        PluginConfig config = config();
        if (config == null || !config.ambientEnabled()) {
            return false;
        }
        if (!forced && !config.canReceiveAmbient(player)) {
            return false;
        }
        long now = player.getWorld().getGameTime();
        UUID playerId = player.getUniqueId();
        if (!forced && now < nextRoll.getOrDefault(playerId, 0L)) {
            return false;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (!forced && random.nextInt(Math.max(1, config.rollChance())) != 0) {
            return false;
        }
        fillPool(player, now, forced, config);
        int attempts = Math.max(1, config.rollAttempts());
        for (int attempt = 0; attempt < attempts && !pool.isEmpty(); attempt++) {
            AmbientEvent event = take(random, config);
            if (event == null) {
                break;
            }
            if (!forced && !config.canReceiveEvent(player, event.id())) {
                continue;
            }
            if (!forced && !event.canAmbient(player)) {
                continue;
            }
            TriggerResult result = AmbientEvents.trigger(event, player);
            if (!result.success()) {
                continue;
            }
            cooldowns.computeIfAbsent(playerId, id -> new HashMap<>()).put(
                    event.id(),
                    now + (forced ? 0 : config.cooldownTicks(event))
            );
            if (!forced) {
                int min = config.nextRollMinSeconds();
                int max = config.nextRollMaxSeconds();
                int span = Math.max(0, max - min);
                int seconds = min + (span == 0 ? 0 : random.nextInt(span + 1));
                nextRoll.put(playerId, now + 20L * seconds);
            }
            return true;
        }
        return false;
    }

    private static void fillPool(Player player, long now, boolean forced, PluginConfig config) {
        pool.clear();
        Map<String, Long> own = cooldowns.get(player.getUniqueId());
        for (AmbientEvent event : AmbientEvents.all()) {
            if (!config.eventEnabled(event)) {
                continue;
            }
            if (!forced && !config.canReceiveEvent(player, event.id())) {
                continue;
            }
            if (!forced && own != null && now < own.getOrDefault(event.id(), 0L)) {
                continue;
            }
            pool.add(event);
        }
    }

    private static AmbientEvent take(java.util.Random random, PluginConfig config) {
        int[] weights = new int[pool.size()];
        for (int i = 0; i < pool.size(); i++) {
            weights[i] = config.weight(pool.get(i));
        }
        int total = Weights.total(weights);
        if (total <= 0) {
            pool.clear();
            return null;
        }
        int index = Weights.index(weights, random.nextInt(total));
        if (index < 0 || index >= pool.size()) {
            pool.clear();
            return null;
        }
        return pool.remove(index);
    }

    private static PluginConfig config() {
        SilentlyPaperPlugin plugin = SilentlyPaperPlugin.get();
        return plugin == null ? null : plugin.settings();
    }
}
