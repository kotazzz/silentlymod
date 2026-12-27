package dev.silently.paper.inventory;

import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.util.NmsPackets;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

public final class FakeSlots {
    public static final int STACKED_COUNT = 99;
    private static final Map<UUID, Fake> active = new HashMap<>();

    private FakeSlots() {
    }

    public static boolean emptyHand(Player player, int ticks) {
        Logger logger = logger();
        if (!NmsPackets.available(player, logger)) {
            return false;
        }
        PlayerInventory inventory = player.getInventory();
        int slot = inventory.getHeldItemSlot();
        ItemStack held = inventory.getItem(slot);
        if (held == null || held.getType().isAir()) {
            return false;
        }
        if (!NmsPackets.sendSlot(player, slot, held, 0, logger)) {
            return false;
        }
        active.put(player.getUniqueId(), Fake.one(ticks, slot));
        return true;
    }

    public static boolean stacked(Player player, int ticks) {
        Logger logger = logger();
        if (!NmsPackets.available(player, logger)) {
            return false;
        }
        PlayerInventory inventory = player.getInventory();
        boolean any = false;
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            any = true;
            if (!NmsPackets.sendSlot(player, slot, stack, STACKED_COUNT, logger)) {
                return false;
            }
        }
        ItemStack offhand = inventory.getItemInOffHand();
        if (offhand != null && !offhand.getType().isAir()) {
            any = true;
            if (!NmsPackets.sendSlot(player, 40, offhand, STACKED_COUNT, logger)) {
                return false;
            }
        }
        if (!any) {
            return false;
        }
        active.put(player.getUniqueId(), Fake.all(ticks));
        return true;
    }

    public static void tickAll() {
        if (active.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Fake>> iterator = active.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Fake> entry = iterator.next();
            Fake fake = entry.getValue();
            fake.ticks--;
            Player player = org.bukkit.Bukkit.getPlayer(entry.getKey());
            if (player == null) {
                iterator.remove();
                continue;
            }
            if (fake.ticks > 0) {
                continue;
            }
            restore(player, fake);
            iterator.remove();
        }
    }

    public static void restoreAll() {
        for (Map.Entry<UUID, Fake> entry : active.entrySet()) {
            Player player = org.bukkit.Bukkit.getPlayer(entry.getKey());
            if (player != null) {
                restore(player, entry.getValue());
            }
        }
        active.clear();
    }

    public static void clear() {
        restoreAll();
    }

    private static void restore(Player player, Fake fake) {
        Logger logger = logger();
        PlayerInventory inventory = player.getInventory();
        if (fake.all) {
            for (int slot = 0; slot < 36; slot++) {
                NmsPackets.sendSlot(player, slot, inventory.getItem(slot), -1, logger);
            }
            NmsPackets.sendSlot(player, 40, inventory.getItemInOffHand(), -1, logger);
            return;
        }
        NmsPackets.sendSlot(player, fake.slot, inventory.getItem(fake.slot), -1, logger);
    }

    private static Logger logger() {
        SilentlyPaperPlugin plugin = SilentlyPaperPlugin.get();
        return plugin == null ? org.bukkit.Bukkit.getLogger() : plugin.getLogger();
    }

    private static final class Fake {
        private int ticks;
        private final boolean all;
        private final int slot;

        private Fake(int ticks, boolean all, int slot) {
            this.ticks = ticks;
            this.all = all;
            this.slot = slot;
        }

        private static Fake all(int ticks) {
            return new Fake(ticks, true, -1);
        }

        private static Fake one(int ticks, int slot) {
            return new Fake(ticks, false, slot);
        }
    }
}
