package dev.silently.paper.item;

import dev.silently.paper.PluginLang;

import dev.silently.paper.SilentlyPaperPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class RenamedItems {
    public static final int RESTORE_TICKS = 15;
    public static final String FAKE_NAME = "?";

    private static NamespacedKey keyMark;
    private static NamespacedKey keyAbsent;
    private static NamespacedKey keyName;
    private static NamespacedKey keySince;

    private static final Map<UUID, Attention> hands = new HashMap<>();

    private RenamedItems() {
    }

    public static void init(SilentlyPaperPlugin plugin) {
        keyMark = new NamespacedKey(plugin, "renamed");
        keyAbsent = new NamespacedKey(plugin, "name_absent");
        keyName = new NamespacedKey(plugin, "name");
        keySince = new NamespacedKey(plugin, "since");
    }

    public static boolean isMarked(ItemStack stack) {
        if (stack == null || stack.getType().isAir() || keyMark == null) {
            return false;
        }
        ItemMeta meta = stack.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(keyMark, PersistentDataType.BYTE);
    }

    public static void mark(Player player, ItemStack stack) {
        if (keyMark == null) {
            return;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return;
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        Component original = meta.displayName();
        pdc.set(keyMark, PersistentDataType.BYTE, (byte) 1);
        pdc.set(keySince, PersistentDataType.LONG, player.getWorld().getGameTime());
        if (original == null) {
            pdc.set(keyAbsent, PersistentDataType.BYTE, (byte) 1);
            pdc.remove(keyName);
        } else {
            pdc.set(keyAbsent, PersistentDataType.BYTE, (byte) 0);
            pdc.set(keyName, PersistentDataType.STRING, GsonComponentSerializer.gson().serialize(original));
        }
        meta.displayName(Component.text(FAKE_NAME));
        stack.setItemMeta(meta);
    }

    public static void tickAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            tickHand(player);
        }
    }

    public static void appendStatus(Server server, List<Component> lines) {
        for (Player player : server.getOnlinePlayers()) {
            PlayerInventory inventory = player.getInventory();
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (!isMarked(stack)) {
                    continue;
                }
                lines.add(PluginLang.translatableArgs(
                        "commands.silently.scheduler.rename",
                        player.displayName(),
                        plainName(stack),
                        Component.text(slot)
                ));
            }
            ItemStack carried = player.getItemOnCursor();
            if (isMarked(carried)) {
                lines.add(PluginLang.translatableArgs(
                        "commands.silently.scheduler.rename.cursor",
                        player.displayName(),
                        plainName(carried)
                ));
            }
        }
    }

    private static void tickHand(Player player) {
        ItemStack carried = player.getItemOnCursor();
        if (isMarked(carried)) {
            advance(player, "cursor", () -> restore(player, carried));
            return;
        }
        int selected = player.getInventory().getHeldItemSlot();
        ItemStack held = player.getInventory().getItem(selected);
        if (isMarked(held)) {
            advance(player, "hand:" + selected, () -> restore(player, held));
            return;
        }
        Attention attention = hands.get(player.getUniqueId());
        if (attention != null) {
            attention.key = "";
            attention.ticks = 0;
        }
    }

    private static void advance(Player player, String key, Runnable restore) {
        Attention attention = hands.computeIfAbsent(player.getUniqueId(), id -> new Attention());
        if (!key.equals(attention.key)) {
            attention.key = key;
            attention.ticks = 0;
        }
        attention.ticks++;
        ItemStack stack = "cursor".equals(key)
                ? player.getItemOnCursor()
                : player.getInventory().getItemInMainHand();
        if (attention.ticks >= RESTORE_TICKS && ready(player, stack)) {
            restore.run();
            attention.key = "";
            attention.ticks = 0;
        }
    }

    private static boolean ready(Player player, ItemStack stack) {
        if (!isMarked(stack)) {
            return false;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return false;
        }
        Long since = meta.getPersistentDataContainer().get(keySince, PersistentDataType.LONG);
        if (since == null) {
            return false;
        }
        return player.getWorld().getGameTime() >= since + RESTORE_TICKS;
    }

    private static void restore(Player player, ItemStack stack) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null || !isMarked(stack)) {
            return;
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        Byte absent = pdc.get(keyAbsent, PersistentDataType.BYTE);
        if (absent != null && absent == 1) {
            meta.displayName(null);
        } else {
            String json = pdc.get(keyName, PersistentDataType.STRING);
            if (json == null || json.isBlank()) {
                meta.displayName(null);
            } else {
                meta.displayName(GsonComponentSerializer.gson().deserialize(json));
            }
        }
        pdc.remove(keyMark);
        pdc.remove(keyAbsent);
        pdc.remove(keyName);
        pdc.remove(keySince);
        stack.setItemMeta(meta);
        player.updateInventory();
    }

    private static Component plainName(ItemStack stack) {
        ItemStack copy = new ItemStack(stack.getType());
        ItemMeta meta = copy.getItemMeta();
        if (meta != null) {
            meta.displayName(PluginLang.translatableArgs(stack.getType().translationKey()));
            copy.setItemMeta(meta);
        }
        return PluginLang.translatableArgs(stack.getType().translationKey());
    }

    private static final class Attention {
        private String key = "";
        private int ticks;
    }
}