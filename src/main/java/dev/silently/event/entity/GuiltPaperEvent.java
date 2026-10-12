package dev.silently.event.entity;

import dev.silently.ambient.PhraseLists;
import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class GuiltPaperEvent implements AmbientEvent {
    public static final String ID = "guilt";
    private static final String KEY = "silently_guilt";
    private static final Map<UUID, Watch> watches = new HashMap<>();

    static {
        NeoForge.EVENT_BUS.addListener(GuiltPaperEvent::onDrops);
        NeoForge.EVENT_BUS.addListener(GuiltPaperEvent::onToss);
        NeoForge.EVENT_BUS.addListener(GuiltPaperEvent::onTick);
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        CurseQueue.arm(player, CurseKind.GUILT);
        return TriggerResult.ok(Component.translatable("commands.silently.event.guilt.success"));
    }

    private static void onDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!CurseQueue.has(player, CurseKind.GUILT) || event.getEntity() instanceof ServerPlayer) {
            return;
        }
        CurseQueue.clear(player, CurseKind.GUILT);
        ItemStack paper = new ItemStack(Items.PAPER);
        paper.set(
                DataComponents.CUSTOM_NAME,
                Component.translatable(PhraseLists.paperLine(player.getRandom())).withStyle(ChatFormatting.RED)
        );
        CompoundTag tag = paper.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putBoolean(KEY, true);
        CustomData.set(DataComponents.CUSTOM_DATA, paper, tag);
        event.getDrops().add(new ItemEntity(
                player.serverLevel(),
                event.getEntity().getX(),
                event.getEntity().getY(),
                event.getEntity().getZ(),
                paper
        ));
        watches.put(player.getUUID(), new Watch(player.serverLevel().getGameTime() + 20L * 60));
    }

    private static void onToss(ItemTossEvent event) {
        if (!isGuilt(event.getEntity().getItem())) {
            return;
        }
        event.setCanceled(true);
        if (event.getPlayer() instanceof ServerPlayer player) {
            watches.remove(player.getUUID());
        }
    }

    private static void onTick(ServerTickEvent.Post event) {
        if (watches.isEmpty()) {
            return;
        }
        watches.entrySet().removeIf(entry -> {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                return event.getServer().overworld().getGameTime() > entry.getValue().untilTick;
            }
            return settle(player, entry.getValue());
        });
    }

    private static boolean settle(ServerPlayer player, Watch watch) {
        wipeForeignSlots(player);
        Inventory inventory = player.getInventory();
        int found = -1;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!isGuilt(stack)) {
                continue;
            }
            if (found >= 0) {
                inventory.setItem(slot, ItemStack.EMPTY);
                continue;
            }
            found = slot;
        }
        ItemStack carried = player.containerMenu.getCarried();
        if (isGuilt(carried)) {
            player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        if (found < 0) {
            return player.serverLevel().getGameTime() > watch.untilTick;
        }
        if (watch.home < 0) {
            watch.home = found;
            return false;
        }
        if (found != watch.home) {
            inventory.setItem(found, ItemStack.EMPTY);
            player.inventoryMenu.broadcastChanges();
            return true;
        }
        return false;
    }

    private static void wipeForeignSlots(ServerPlayer player) {
        wipeMenu(player, player.inventoryMenu);
        if (player.containerMenu != player.inventoryMenu) {
            wipeMenu(player, player.containerMenu);
        }
    }

    private static void wipeMenu(ServerPlayer player, AbstractContainerMenu menu) {
        boolean changed = false;
        for (Slot slot : menu.slots) {
            if (slot.container == player.getInventory()) {
                continue;
            }
            if (isGuilt(slot.getItem())) {
                slot.set(ItemStack.EMPTY);
                changed = true;
            }
        }
        if (changed) {
            menu.broadcastChanges();
        }
    }

    private static boolean isGuilt(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.PAPER)) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(KEY);
    }

    private static final class Watch {
        private final long untilTick;
        private int home = -1;

        private Watch(long untilTick) {
            this.untilTick = untilTick;
        }
    }
}
