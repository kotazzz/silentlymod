package dev.silently.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class RenamedItems {
    public static final int RESTORE_TICKS = 15;
    public static final String FAKE_NAME = "?";

    private static final String KEY = "silently_renamed";
    private static final String ABSENT = "silently_name_absent";
    private static final String NAME = "silently_name";
    private static final String SINCE = "silently_since";

    private static final Map<UUID, Attention> hands = new HashMap<>();
    private static final Map<UUID, Hover> hovers = new HashMap<>();

    private RenamedItems() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(RenamedItems::onServerTick);
        NeoForge.EVENT_BUS.addListener(RenamedItems::onServerStopping);
    }

    public static boolean isMarked(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(KEY);
    }

    public static void mark(ServerPlayer player, ItemStack stack) {
        Component original = stack.get(DataComponents.CUSTOM_NAME);
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putBoolean(KEY, true);
        tag.putLong(SINCE, player.serverLevel().getGameTime());
        if (original == null) {
            tag.putBoolean(ABSENT, true);
            tag.remove(NAME);
        } else {
            tag.putBoolean(ABSENT, false);
            tag.putString(NAME, Component.Serializer.toJson(original, player.registryAccess()));
        }
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(FAKE_NAME));
    }

    public static void setHover(ServerPlayer player, boolean hovering, int containerId, int slot) {
        Hover hover = hovers.computeIfAbsent(player.getUUID(), id -> new Hover());
        if (!hovering) {
            hover.active = false;
            hover.ticks = 0;
            return;
        }
        if (hover.containerId != containerId || hover.slot != slot) {
            hover.ticks = 0;
        }
        hover.active = true;
        hover.containerId = containerId;
        hover.slot = slot;
    }

    public static void appendStatus(MinecraftServer server, List<Component> lines) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Inventory inventory = player.getInventory();
            for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (!isMarked(stack)) {
                    continue;
                }
                lines.add(Component.translatable(
                        "commands.silently.scheduler.rename",
                        player.getDisplayName(),
                        plainName(stack),
                        slot
                ));
            }
            ItemStack carried = player.containerMenu.getCarried();
            if (isMarked(carried)) {
                lines.add(Component.translatable(
                        "commands.silently.scheduler.rename.cursor",
                        player.getDisplayName(),
                        plainName(carried)
                ));
            }
        }
    }

    public static void sync(ServerPlayer player) {
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu != player.inventoryMenu) {
            player.containerMenu.broadcastChanges();
        }
    }

    public static void syncInventorySlot(ServerPlayer player, int slot) {
        player.connection.send(new ClientboundContainerSetSlotPacket(
                -2,
                0,
                slot,
                player.getInventory().getItem(slot)
        ));
        sync(player);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            tickHand(player);
            tickHover(player);
        }
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        hands.clear();
        hovers.clear();
    }

    private static void tickHand(ServerPlayer player) {
        ItemStack carried = player.containerMenu.getCarried();
        if (isMarked(carried)) {
            advance(player, "cursor", () -> {
                restore(player, carried);
                sync(player);
            });
            return;
        }
        int selected = player.getInventory().selected;
        ItemStack held = player.getInventory().getItem(selected);
        if (isMarked(held)) {
            advance(player, "hand:" + selected, () -> {
                restore(player, held);
                syncInventorySlot(player, selected);
            });
            return;
        }
        Attention attention = hands.get(player.getUUID());
        if (attention != null) {
            attention.key = "";
            attention.ticks = 0;
        }
    }

    private static void tickHover(ServerPlayer player) {
        Hover hover = hovers.get(player.getUUID());
        if (hover == null || !hover.active) {
            return;
        }
        if (player.containerMenu.containerId != hover.containerId
                || hover.slot < 0
                || hover.slot >= player.containerMenu.slots.size()) {
            hover.active = false;
            hover.ticks = 0;
            return;
        }
        Slot slot = player.containerMenu.getSlot(hover.slot);
        ItemStack stack = slot.getItem();
        if (!isMarked(stack)) {
            hover.active = false;
            hover.ticks = 0;
            return;
        }
        hover.ticks++;
        if (hover.ticks < RESTORE_TICKS || !ready(player, stack)) {
            return;
        }
        restore(player, stack);
        if (slot.container == player.getInventory() && slot.getContainerSlot() < Inventory.INVENTORY_SIZE) {
            syncInventorySlot(player, slot.getContainerSlot());
        } else {
            sync(player);
        }
        hover.active = false;
        hover.ticks = 0;
    }

    private static void advance(ServerPlayer player, String key, Runnable restore) {
        Attention attention = hands.computeIfAbsent(player.getUUID(), id -> new Attention());
        if (!key.equals(attention.key)) {
            attention.key = key;
            attention.ticks = 0;
        }
        attention.ticks++;
        ItemStack stack = "cursor".equals(key)
                ? player.containerMenu.getCarried()
                : player.getInventory().getItem(player.getInventory().selected);
        if (attention.ticks >= RESTORE_TICKS && ready(player, stack)) {
            restore.run();
            attention.key = "";
            attention.ticks = 0;
        }
    }

    private static boolean ready(ServerPlayer player, ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return false;
        }
        long since = data.copyTag().getLong(SINCE);
        return player.serverLevel().getGameTime() >= since + RESTORE_TICKS;
    }

    private static void restore(ServerPlayer player, ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!tag.getBoolean(KEY)) {
            return;
        }
        if (tag.getBoolean(ABSENT) || !tag.contains(NAME)) {
            stack.remove(DataComponents.CUSTOM_NAME);
        } else {
            Component original = Component.Serializer.fromJson(tag.getString(NAME), player.registryAccess());
            if (original == null) {
                stack.remove(DataComponents.CUSTOM_NAME);
            } else {
                stack.set(DataComponents.CUSTOM_NAME, original);
            }
        }
        tag.remove(KEY);
        tag.remove(ABSENT);
        tag.remove(NAME);
        tag.remove(SINCE);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    private static Component plainName(ItemStack stack) {
        return new ItemStack(stack.getItem()).getHoverName();
    }

    private static final class Attention {
        private String key = "";
        private int ticks;
    }

    private static final class Hover {
        private int containerId = -1;
        private int slot = -1;
        private int ticks;
        private boolean active;
    }
}
