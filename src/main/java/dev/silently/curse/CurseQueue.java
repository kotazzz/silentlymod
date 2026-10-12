package dev.silently.curse;

import dev.silently.network.ClientCuePayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.PacketDistributor;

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

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CurseQueue::onServerStopping);
    }

    public static void arm(ServerPlayer player, CurseKind kind) {
        Curse curse = curses
                .computeIfAbsent(player.getUUID(), id -> new EnumMap<>(CurseKind.class))
                .computeIfAbsent(kind, ignored -> new Curse());
        curse.stage = 0;
        curse.uses = kind == CurseKind.FRAGILE ? 6 : 0;
        curse.expireTick = kind == CurseKind.FRAGILE ? player.serverLevel().getGameTime() + 20L * 90 : 0L;
        if (kind == CurseKind.SWALLOW_CHAT) {
            clear(player, CurseKind.FAKE_COMMAND);
            send(player, "chat", "swallow");
        } else if (kind == CurseKind.FAKE_COMMAND) {
            clear(player, CurseKind.SWALLOW_CHAT);
            send(player, "chat", "command");
        } else if (kind == CurseKind.NAMELESS) {
            send(player, "container", "");
        }
    }

    public static boolean has(ServerPlayer player, CurseKind kind) {
        Curse curse = curse(player.getUUID(), kind);
        if (curse == null) {
            return false;
        }
        if (kind == CurseKind.FRAGILE && player.serverLevel().getGameTime() >= curse.expireTick) {
            clear(player, kind);
            return false;
        }
        return true;
    }

    public static int stage(ServerPlayer player, CurseKind kind) {
        Curse curse = curse(player.getUUID(), kind);
        return curse == null ? -1 : curse.stage;
    }

    public static void setStage(ServerPlayer player, CurseKind kind, int stage) {
        Curse curse = curse(player.getUUID(), kind);
        if (curse != null) {
            curse.stage = stage;
        }
    }

    public static void clear(ServerPlayer player, CurseKind kind) {
        clear(player.getUUID(), kind);
    }

    public static boolean scaleFragile(LivingEntity entity, ItemStack stack) {
        if (!(entity instanceof ServerPlayer player) || entity.hasInfiniteMaterials() || !has(player, CurseKind.FRAGILE)) {
            return false;
        }
        if (!stack.isDamageableItem() || stack.getMaxDamage() - stack.getDamageValue() < 100) {
            return false;
        }
        Curse curse = curse(player.getUUID(), CurseKind.FRAGILE);
        if (curse == null) {
            return false;
        }
        curse.uses--;
        if (curse.uses <= 0) {
            clear(player, CurseKind.FRAGILE);
        }
        return true;
    }

    public static void sync(ServerPlayer player) {
        if (has(player, CurseKind.SWALLOW_CHAT)) {
            send(player, "chat", "swallow");
        } else if (has(player, CurseKind.FAKE_COMMAND)) {
            send(player, "chat", "command");
        }
        if (has(player, CurseKind.NAMELESS)) {
            send(player, "container", "");
        }
    }

    public static void appendStatus(MinecraftServer server, List<Component> lines) {
        for (Map.Entry<UUID, EnumMap<CurseKind, Curse>> entry : curses.entrySet()) {
            if (entry.getValue().isEmpty()) {
                continue;
            }
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            Component name = player == null
                    ? Component.translatable("commands.silently.scheduler.offline", entry.getKey().toString())
                    : player.getDisplayName();
            for (CurseKind kind : entry.getValue().keySet()) {
                lines.add(Component.translatable(
                        "commands.silently.scheduler.curse",
                        name,
                        Component.translatable(kind.translationKey())
                ));
            }
        }
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        curses.clear();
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

    private static void send(ServerPlayer player, String cue, String data) {
        PacketDistributor.sendToPlayer(player, new ClientCuePayload(cue, data));
    }

    public static List<UUID> armedPlayers() {
        return new ArrayList<>(curses.keySet());
    }

    private static final class Curse {
        private int stage;
        private int uses;
        private long expireTick;
    }
}
