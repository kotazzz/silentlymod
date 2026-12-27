package dev.silently.paper.listener;

import dev.silently.paper.PluginLang;

import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.ambient.PhraseLists;
import dev.silently.paper.curse.CurseKind;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.event.player.DoorStuckEvent;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.Nameable;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class CurseListeners implements Listener {
    private static final int BED_RANGE_SQR = 36;
    public static final String GUILT_PDC = "guilt";

    private final SilentlyPaperPlugin plugin;
    private NamespacedKey guiltKey;
    private final Map<UUID, GuiltWatch> guiltWatches = new HashMap<>();

    public CurseListeners(SilentlyPaperPlugin plugin) {
        this.plugin = plugin;
        this.guiltKey = new NamespacedKey(plugin, GUILT_PDC);
    }

    public void tick() {
        if (guiltWatches.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, GuiltWatch>> iterator = guiltWatches.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, GuiltWatch> entry = iterator.next();
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null || !player.isOnline()) {
                iterator.remove();
                continue;
            }
            if (settleGuilt(player, entry.getValue())) {
                iterator.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBedUse(PlayerInteractEvent event) {
        if (event.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        Player player = event.getPlayer();
        if (!CurseQueue.has(player, CurseKind.BED)) {
            return;
        }
        if (!block.getBlockData().getMaterial().name().endsWith("_BED") && !Tag.BEDS.isTagged(block.getType())) {
            return;
        }
        if (player.getLocation().distanceSquared(block.getLocation().add(0.5, 0.5, 0.5)) > BED_RANGE_SQR) {
            return;
        }
        if (CurseQueue.stage(player, CurseKind.BED) >= 1) {
            CurseQueue.clear(player, CurseKind.BED);
            return;
        }
        event.setCancelled(true);
        CurseQueue.setStage(player, CurseKind.BED, 1);
        player.sendActionBar(PluginLang.translatableArgs("event.silently.bed.watched"));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDoorUse(PlayerInteractEvent event) {
        if (event.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        DoorStuckEvent.onDoorUse(event.getPlayer(), block);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (CurseQueue.has(player, CurseKind.SWALLOW_CHAT)) {
            event.setCancelled(true);
            Bukkit.getScheduler().runTask(plugin, () -> CurseQueue.clear(player, CurseKind.SWALLOW_CHAT));
            return;
        }
        if (!CurseQueue.has(player, CurseKind.FAKE_COMMAND)) {
            return;
        }
        event.setCancelled(true);
        String text = PlainTextComponentSerializer.plainText().serialize(event.message());
        Bukkit.getScheduler().runTask(plugin, () -> {
            CurseQueue.clear(player, CurseKind.FAKE_COMMAND);
            replyFakeCommand(player, text);
        });
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent event) {
        Player player = event.getEntity().getKiller();
        if (player == null || event.getEntity() instanceof Player) {
            return;
        }
        if (!CurseQueue.has(player, CurseKind.GUILT)) {
            return;
        }
        CurseQueue.clear(player, CurseKind.GUILT);
        ItemStack paper = new ItemStack(Material.PAPER);
        ItemMeta meta = paper.getItemMeta();
        if (meta != null) {
            meta.displayName(PluginLang.translatableArgs(PhraseLists.paperLine(ThreadLocalRandom.current()))
                    .color(NamedTextColor.RED));
            meta.getPersistentDataContainer().set(guiltKey, PersistentDataType.BYTE, (byte) 1);
            paper.setItemMeta(meta);
        }
        event.getDrops().add(paper);
        guiltWatches.put(player.getUniqueId(), new GuiltWatch(player.getWorld().getGameTime() + 20L * 60));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDropGuilt(PlayerDropItemEvent event) {
        if (isGuiltPaper(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
            guiltWatches.remove(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFragile(PlayerItemDamageEvent event) {
        if (CurseQueue.scaleFragile(event.getPlayer(), event.getItem())) {
            event.setDamage(event.getDamage() * 10);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onNamelessOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        if (!CurseQueue.has(player, CurseKind.NAMELESS)) {
            return;
        }
        InventoryType type = event.getInventory().getType();
        if (type != InventoryType.CHEST && type != InventoryType.BARREL) {
            return;
        }
        CurseQueue.clear(player, CurseKind.NAMELESS);
        if (event.getInventory().getLocation() == null) {
            return;
        }
        Block block = event.getInventory().getLocation().getBlock();
        if (!(block.getState() instanceof Container container)) {
            return;
        }
        event.setCancelled(true);
        if (container instanceof Nameable nameable) {
            nameable.customName(Component.empty());
            container.update(true);
        }
        Bukkit.getScheduler().runTask(plugin, () -> player.openInventory(container.getInventory()));
    }

    private void replyFakeCommand(Player player, String text) {
        String message = text == null ? "" : text.trim();
        if (message.startsWith("/")) {
            message = message.substring(1).trim();
        }
        if (message.isEmpty()) {
            return;
        }
        if (message.length() > 256) {
            message = message.substring(0, 256);
        }
        player.sendMessage(PluginLang.translatableArgs("command.unknown.command"));
        Component context = Component.text(message)
                .color(NamedTextColor.GRAY)
                .append(PluginLang.translatableArgs("command.context.here")
                        .color(NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, true));
        player.sendMessage(context);
    }

    private boolean isGuiltPaper(ItemStack stack) {
        if (stack == null || stack.getType() != Material.PAPER) {
            return false;
        }
        ItemMeta meta = stack.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(guiltKey, PersistentDataType.BYTE);
    }

    private boolean settleGuilt(Player player, GuiltWatch watch) {
        wipeForeignGuilt(player);
        int found = -1;
        for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!isGuiltPaper(stack)) {
                continue;
            }
            if (found >= 0) {
                player.getInventory().setItem(slot, null);
                continue;
            }
            found = slot;
        }
        ItemStack carried = player.getItemOnCursor();
        if (isGuiltPaper(carried)) {
            player.setItemOnCursor(null);
        }
        if (found < 0) {
            return player.getWorld().getGameTime() > watch.untilTick;
        }
        if (watch.home < 0) {
            watch.home = found;
            return false;
        }
        if (found != watch.home) {
            player.getInventory().setItem(found, null);
            player.updateInventory();
            return true;
        }
        return false;
    }

    private void wipeForeignGuilt(Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top.getHolder() != player) {
            for (int slot = 0; slot < top.getSize(); slot++) {
                ItemStack stack = top.getItem(slot);
                if (isGuiltPaper(stack)) {
                    top.setItem(slot, null);
                }
            }
        }
    }

    private static final class GuiltWatch {
        private final long untilTick;
        private int home = -1;

        private GuiltWatch(long untilTick) {
            this.untilTick = untilTick;
        }
    }
}