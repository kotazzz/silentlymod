package dev.silently.paper.event;

import dev.silently.paper.PluginLang;

import dev.silently.paper.item.RenamedItems;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class ItemRenameEvent implements AmbientEvent {
    public static final String ID = "rename";
    private static final int INVENTORY_SIZE = 36;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public EventParity parity() {
        return EventParity.DEGRADED;
    }

    @Override
    public TriggerResult trigger(Player player) {
        PlayerInventory inventory = player.getInventory();
        List<Integer> slots = new ArrayList<>();
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack != null && !stack.getType().isAir() && !RenamedItems.isMarked(stack)) {
                slots.add(slot);
            }
        }
        if (slots.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.rename.failure"));
        }
        int slot = slots.get(ThreadLocalRandom.current().nextInt(slots.size()));
        ItemStack stack = inventory.getItem(slot);
        if (stack == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.rename.failure"));
        }
        Component name = PluginLang.translatableArgs(stack.getType().translationKey());
        RenamedItems.mark(player, stack);
        player.updateInventory();
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.rename.success", name, slot));
    }
}