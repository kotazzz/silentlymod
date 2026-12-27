package dev.silently.event;

import dev.silently.inventory.FakeSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class HotbarNudgeEvent implements AmbientEvent {
    public static final String ID = "hotbar_nudge";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        int size = Inventory.getSelectionSize();
        List<Integer> sources = new ArrayList<>();
        for (int slot = 0; slot < size; slot++) {
            if (!inventory.getItem(slot).isEmpty()) {
                sources.add(slot);
            }
        }
        if (sources.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.hotbar_nudge.failure"));
        }
        int source = sources.get(player.getRandom().nextInt(sources.size()));
        int destination = source + (player.getRandom().nextBoolean() ? 1 : -1);
        if (destination < 0) {
            destination = 1;
        } else if (destination >= size) {
            destination = size - 2;
        }
        ItemStack moving = inventory.getItem(source).copy();
        ItemStack displaced = inventory.getItem(destination).copy();
        inventory.setItem(source, displaced);
        inventory.setItem(destination, moving);
        FakeSlots.syncSlot(player, source);
        FakeSlots.syncSlot(player, destination);
        player.inventoryMenu.broadcastChanges();
        if (displaced.isEmpty()) {
            return TriggerResult.ok(Component.translatable(
                    "commands.silently.event.hotbar_nudge.success",
                    moving.getHoverName(),
                    source,
                    destination
            ));
        }
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.hotbar_nudge.swapped",
                moving.getHoverName(),
                source,
                displaced.getHoverName(),
                destination
        ));
    }
}
