package dev.silently.paper.event;

import dev.silently.paper.PluginLang;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class InventoryMoveEvent implements AmbientEvent {
    public static final String ID = "inventory";
    private static final int HOTBAR_END = 9;
    private static final int INVENTORY_SIZE = 36;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(Player player) {
        PlayerInventory inventory = player.getInventory();
        List<Integer> sources = new ArrayList<>();
        for (int slot = HOTBAR_END; slot < INVENTORY_SIZE; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack != null && !stack.getType().isAir()) {
                sources.add(slot);
            }
        }
        if (sources.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.inventory.failure"));
        }
        int source = sources.get(ThreadLocalRandom.current().nextInt(sources.size()));
        int destination = ThreadLocalRandom.current().nextInt(INVENTORY_SIZE - 1);
        if (destination >= source) {
            destination++;
        }
        ItemStack moving = inventory.getItem(source);
        ItemStack displaced = inventory.getItem(destination);
        if (moving == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.inventory.failure"));
        }
        ItemStack movingCopy = moving.clone();
        ItemStack displacedCopy = displaced == null || displaced.getType().isAir() ? null : displaced.clone();
        inventory.setItem(source, displacedCopy);
        inventory.setItem(destination, movingCopy);
        player.updateInventory();
        Component movingName = PluginLang.translatableArgs(movingCopy.getType().translationKey());
        if (displacedCopy == null) {
            return TriggerResult.ok(PluginLang.translatableArgs(
                    "commands.silently.event.inventory.success",
                    movingName,
                    source,
                    destination
            ));
        }
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.inventory.swapped",
                movingName,
                source,
                PluginLang.translatableArgs(displacedCopy.getType().translationKey()),
                destination
        ));
    }
}