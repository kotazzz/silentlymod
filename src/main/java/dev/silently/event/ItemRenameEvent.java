package dev.silently.event;

import dev.silently.item.RenamedItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ItemRenameEvent implements AmbientEvent {
    public static final String ID = "rename";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        List<Integer> slots = new ArrayList<>();
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && !RenamedItems.isMarked(stack)) {
                slots.add(slot);
            }
        }
        if (slots.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.rename.failure"));
        }
        int slot = slots.get(player.getRandom().nextInt(slots.size()));
        ItemStack stack = inventory.getItem(slot);
        Component name = new ItemStack(stack.getItem()).getHoverName();
        RenamedItems.mark(player, stack);
        RenamedItems.syncInventorySlot(player, slot);
        return TriggerResult.ok(Component.translatable("commands.silently.event.rename.success", name, slot));
    }
}
