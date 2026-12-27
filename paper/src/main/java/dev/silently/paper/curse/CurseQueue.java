package dev.silently.paper.curse;

import dev.silently.paper.PluginLang;

import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class CurseQueue {
    private static final Map<UUID, EnumMap<CurseKind, Curse>> curses = new HashMap<>();

    private CurseQueue() {
    }

    public static void arm(Player player, CurseKind kind) {
        World world = player.getWorld();
        Curse curse = curses
                .computeIfAbsent(player.getUniqueId(), id -> new EnumMap<>(CurseKind.class))
                .computeIfAbsent(kind, ignored -> new Curse());
        curse.stage = 0;
        curse.uses = kind == CurseKind.FRAGILE ? 6 : 0;
        curse.expireTick = kind == CurseKind.FRAGILE ? world.getGameTime() + 20L * 90 : 0L;
        if (kind == CurseKind.SWALLOW_CHAT) {
            clear(player, CurseKind.FAKE_COMMAND);
        } else if (kind == CurseKind.FAKE_COMMAND) {
            clear(player, CurseKind.SWALLOW_CHAT);
        }
    }

    public static boolean has(Player player, CurseKind kind) {
        Curse curse = curse(player.getUniqueId(), kind);
        if (curse == null) {
            return false;
        }
        if (kind == CurseKind.FRAGILE && player.getWorld().getGameTime() >= curse.expireTick) {
            clear(player, kind);
            return false;
        }
        return true;
    }

    public static int stage(Player player, CurseKind kind) {
        Curse curse = curse(player.getUniqueId(), kind);
        return curse == null ? -1 : curse.stage;
    }

    public static void setStage(Player player, CurseKind kind, int stage) {
        Curse curse = curse(player.getUniqueId(), kind);
        if (curse != null) {
            curse.stage = stage;
        }
    }

    public static void clear(Player player, CurseKind kind) {
        clear(player.getUniqueId(), kind);
    }

    public static void clearAll() {
        curses.clear();
    }

    /**
     * Returns true when fragile scaling should apply; decrements remaining uses.
     */
    public static boolean scaleFragile(Player player, ItemStack stack) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return false;
        }
        if (!has(player, CurseKind.FRAGILE)) {
            return false;
        }
        if (!(stack.getItemMeta() instanceof Damageable damageable)) {
            return false;
        }
        int max = stack.getType().getMaxDurability();
        if (max <= 0) {
            return false;
        }
        int remaining = max - damageable.getDamage();
        if (remaining < 100) {
            return false;
        }
        Curse curse = curse(player.getUniqueId(), CurseKind.FRAGILE);
        if (curse == null) {
            return false;
        }
        curse.uses--;
        if (curse.uses <= 0) {
            clear(player, CurseKind.FRAGILE);
        }
        return true;
    }

    public static void appendStatus(Server server, List<Component> lines) {
        for (Map.Entry<UUID, EnumMap<CurseKind, Curse>> entry : curses.entrySet()) {
            if (entry.getValue().isEmpty()) {
                continue;
            }
            Player player = server.getPlayer(entry.getKey());
            Component name = player == null
                    ? PluginLang.translatableArgs("commands.silently.scheduler.offline", entry.getKey().toString())
                    : player.displayName();
            for (CurseKind kind : entry.getValue().keySet()) {
                lines.add(PluginLang.translatableArgs(
                        "commands.silently.scheduler.curse",
                        name,
                        PluginLang.translatableArgs(kind.translationKey())
                ));
            }
        }
    }

    public static List<UUID> armedPlayers() {
        return new ArrayList<>(curses.keySet());
    }

    private static Curse curse(UUID playerId, CurseKind kind) {
        EnumMap<CurseKind, Curse> map = curses.get(playerId);
        if (map == null) {
            return null;
        }
        return map.get(kind);
    }

    private static void clear(UUID playerId, CurseKind kind) {
        EnumMap<CurseKind, Curse> map = curses.get(playerId);
        if (map == null) {
            return;
        }
        map.remove(kind);
        if (map.isEmpty()) {
            curses.remove(playerId);
        }
    }

    private static final class Curse {
        private int stage;
        private int uses;
        private long expireTick;
    }
}