package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;

import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.BlockSearch;
import dev.silently.paper.world.WoodBlocks;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Openable;
import org.bukkit.block.data.type.Door;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class DoorToggleEvent implements AmbientEvent {
    public static final String ID = "door";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Location pos = BlockSearch.nearest(
                player.getWorld(),
                player.getLocation(),
                12,
                block -> WoodBlocks.isWoodenPassage(block.getBlockData())
        );
        if (pos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.door.failure"));
        }
        Block block = pos.getBlock();
        if (block.getBlockData() instanceof Door door) {
            boolean open = !door.isOpen();
            toggleDoor(block, door, open);
            float pitch = ThreadLocalRandom.current().nextFloat() * 0.1f + 0.9f;
            player.getWorld().playSound(block.getLocation(), WoodBlocks.door(block.getType(), open), 1.0f, pitch);
        } else if (block.getBlockData() instanceof TrapDoor trapDoor) {
            boolean open = !trapDoor.isOpen();
            TrapDoor updated = (TrapDoor) trapDoor.clone();
            updated.setOpen(open);
            block.setBlockData(updated);
            float pitch = ThreadLocalRandom.current().nextFloat() * 0.1f + 0.9f;
            player.getWorld().playSound(block.getLocation(), WoodBlocks.trapdoor(block.getType(), open), 1.0f, pitch);
        }
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.door.success",
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }

    private static void toggleDoor(Block block, Door door, boolean open) {
        Block lower = door.getHalf() == Bisected.Half.BOTTOM ? block : block.getRelative(0, -1, 0);
        Block upper = lower.getRelative(0, 1, 0);
        setDoorHalf(lower, open);
        if (upper.getBlockData() instanceof Door && upper.getType() == lower.getType()) {
            setDoorHalf(upper, open);
        }
    }

    private static void setDoorHalf(Block block, boolean open) {
        if (!(block.getBlockData() instanceof Door door)) {
            return;
        }
        Door updated = (Door) door.clone();
        updated.setOpen(open);
        block.setBlockData(updated);
    }
}