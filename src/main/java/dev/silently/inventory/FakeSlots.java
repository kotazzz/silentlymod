package dev.silently.inventory;

import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class FakeSlots {
    public static final int STACKED_COUNT = 99;

    private static final Map<UUID, Fake> active = new HashMap<>();

    private FakeSlots() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(FakeSlots::onTick);
        NeoForge.EVENT_BUS.addListener(FakeSlots::onStop);
    }

    public static void syncSlot(ServerPlayer player, int slot) {
        player.connection.send(new ClientboundContainerSetSlotPacket(
                ClientboundContainerSetSlotPacket.PLAYER_INVENTORY,
                0,
                slot,
                player.getInventory().getItem(slot)
        ));
    }

    public static boolean emptyHand(ServerPlayer player, int ticks) {
        Inventory inventory = player.getInventory();
        int slot = inventory.selected;
        if (inventory.getItem(slot).isEmpty()) {
            return false;
        }
        player.connection.send(new ClientboundContainerSetSlotPacket(
                ClientboundContainerSetSlotPacket.PLAYER_INVENTORY,
                0,
                slot,
                ItemStack.EMPTY
        ));
        active.put(player.getUUID(), Fake.slots(ticks, slot));
        return true;
    }

    public static boolean stacked(ServerPlayer player, int ticks) {
        Inventory inventory = player.getInventory();
        boolean any = false;
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            any = true;
            player.connection.send(new ClientboundContainerSetSlotPacket(
                    ClientboundContainerSetSlotPacket.PLAYER_INVENTORY,
                    0,
                    slot,
                    stack.copyWithCount(STACKED_COUNT)
            ));
        }
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty()) {
            any = true;
            player.connection.send(new ClientboundContainerSetSlotPacket(
                    ClientboundContainerSetSlotPacket.PLAYER_INVENTORY,
                    0,
                    Inventory.SLOT_OFFHAND,
                    offhand.copyWithCount(STACKED_COUNT)
            ));
        }
        if (!any) {
            return false;
        }
        active.put(player.getUUID(), Fake.all(ticks));
        return true;
    }

    private static void onTick(ServerTickEvent.Post event) {
        if (active.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Fake>> iterator = active.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Fake> entry = iterator.next();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            Fake fake = entry.getValue();
            fake.ticks--;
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

    private static void restore(ServerPlayer player, Fake fake) {
        if (fake.all) {
            for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
                syncSlot(player, slot);
            }
            player.connection.send(new ClientboundContainerSetSlotPacket(
                    ClientboundContainerSetSlotPacket.PLAYER_INVENTORY,
                    0,
                    Inventory.SLOT_OFFHAND,
                    player.getOffhandItem()
            ));
            return;
        }
        syncSlot(player, fake.slot);
    }

    private static void onStop(ServerStoppingEvent event) {
        active.clear();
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

        private static Fake slots(int ticks, int slot) {
            return new Fake(ticks, false, slot);
        }
    }
}
