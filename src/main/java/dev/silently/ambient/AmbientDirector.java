package dev.silently.ambient;

import dev.silently.config.SilentlySettings;
import dev.silently.event.AmbientEvent;
import dev.silently.event.AmbientEvents;
import dev.silently.event.TriggerResult;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class AmbientDirector {
    private static final List<AmbientEvent> pool = new ArrayList<>();
    private static final Map<UUID, Long> nextRoll = new HashMap<>();
    private static final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();
    private static int cursor;

    private AmbientDirector() {
    }

    public static void register() {
        AmbientEvents.touch();
        NeoForge.EVENT_BUS.addListener(AmbientDirector::onServerTick);
        NeoForge.EVENT_BUS.addListener(AmbientDirector::onServerStopping);
        NeoForge.EVENT_BUS.addListener(AmbientDirector::onLogin);
    }

    public static boolean roll(ServerPlayer player) {
        return roll(player, false);
    }

    public static boolean forceRoll(ServerPlayer player) {
        return roll(player, true);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int interval = Math.max(1, SilentlySettings.checkIntervalTicks());
        if (server.getTickCount() % interval != 0) {
            return;
        }
        if (!SilentlySettings.ambientEnabled()) {
            return;
        }
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) {
            return;
        }
        cursor = (cursor + 1) % players.size();
        roll(players.get(cursor), false);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            dev.silently.curse.CurseQueue.sync(player);
        }
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        nextRoll.clear();
        cooldowns.clear();
        pool.clear();
    }

    private static boolean roll(ServerPlayer player, boolean forced) {
        if (!SilentlySettings.ambientEnabled()) {
            return false;
        }
        if (!forced && !SilentlySettings.canReceiveAmbient(player)) {
            return false;
        }
        long now = player.serverLevel().getGameTime();
        UUID playerId = player.getUUID();
        if (!forced && now < nextRoll.getOrDefault(playerId, 0L)) {
            return false;
        }
        if (!forced && player.getRandom().nextInt(Math.max(1, SilentlySettings.rollChance())) != 0) {
            return false;
        }
        fillPool(player, now, forced);
        RandomSource random = player.getRandom();
        int attempts = Math.max(1, SilentlySettings.rollAttempts());
        for (int attempt = 0; attempt < attempts && !pool.isEmpty(); attempt++) {
            AmbientEvent event = take(random);
            if (event == null) {
                break;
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
                    now + (forced ? 0 : SilentlySettings.cooldownTicks(event))
            );
            if (!forced) {
                int min = SilentlySettings.nextRollMinSeconds();
                int max = SilentlySettings.nextRollMaxSeconds();
                int span = Math.max(0, max - min);
                int seconds = min + (span == 0 ? 0 : random.nextInt(span + 1));
                nextRoll.put(playerId, now + 20L * seconds);
            }
            return true;
        }
        return false;
    }

    private static void fillPool(ServerPlayer player, long now, boolean forced) {
        pool.clear();
        Map<String, Long> own = cooldowns.get(player.getUUID());
        for (AmbientEvent event : AmbientEvents.all()) {
            if (!SilentlySettings.eventEnabled(event)) {
                continue;
            }
            if (!forced && own != null && now < own.getOrDefault(event.id(), 0L)) {
                continue;
            }
            pool.add(event);
        }
    }

    private static AmbientEvent take(RandomSource random) {
        int[] weights = new int[pool.size()];
        for (int i = 0; i < pool.size(); i++) {
            weights[i] = SilentlySettings.weight(pool.get(i));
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

    static void forget(UUID playerId) {
        nextRoll.remove(playerId);
        cooldowns.remove(playerId);
    }

    static {
        NeoForge.EVENT_BUS.addListener(AmbientDirector::onLogout);
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Iterator<Map.Entry<UUID, Map<String, Long>>> iterator = cooldowns.entrySet().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getValue().isEmpty()) {
                iterator.remove();
            }
        }
    }
}
