package dev.silently.event;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class InventoryMoveEvent implements AmbientEvent {
    public static final String ID = "inventory";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        int hotbar = Inventory.getSelectionSize();
        List<Integer> sources = new ArrayList<>();
        for (int slot = hotbar; slot < Inventory.INVENTORY_SIZE; slot++) {
            if (!inventory.getItem(slot).isEmpty()) {
                sources.add(slot);
            }
        }
        if (sources.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.inventory.failure"));
        }
        RandomSource random = player.getRandom();
        int source = sources.get(random.nextInt(sources.size()));
        int destination = random.nextInt(Inventory.INVENTORY_SIZE - 1);
        if (destination >= source) {
            destination++;
        }
        ItemStack moving = inventory.getItem(source).copy();
        ItemStack displaced = inventory.getItem(destination).copy();
        inventory.setItem(source, displaced);
        inventory.setItem(destination, moving);
        syncSlot(player, source);
        syncSlot(player, destination);
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu != player.inventoryMenu) {
            player.containerMenu.broadcastChanges();
        }
        if (displaced.isEmpty()) {
            return TriggerResult.ok(Component.translatable(
                    "commands.silently.event.inventory.success",
                    moving.getHoverName(),
                    source,
                    destination
            ));
        }
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.inventory.swapped",
                moving.getHoverName(),
                source,
                displaced.getHoverName(),
                destination
        ));
    }

    private static void syncSlot(ServerPlayer player, int slot) {
        player.connection.send(new ClientboundContainerSetSlotPacket(-2, 0, slot, player.getInventory().getItem(slot)));
    }
}
