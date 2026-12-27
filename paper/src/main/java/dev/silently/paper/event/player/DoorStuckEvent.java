package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.curse.CurseKind;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.world.WoodBlocks;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Openable;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class DoorStuckEvent implements AmbientEvent {
    public static final String ID = "door_stuck";
    private static final Map<UUID, Pending> pending = new HashMap<>();

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 5;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(Player player) {
        CurseQueue.arm(player, CurseKind.DOOR_STUCK);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.door_stuck.success"));
    }

    public static void onDoorUse(Player player, Block block) {
        if (!CurseQueue.has(player, CurseKind.DOOR_STUCK)) {
            return;
        }
        if (!WoodBlocks.isWoodenDoor(block.getBlockData())) {
            return;
        }
        pending.put(player.getUniqueId(), new Pending(block.getWorld(), block.getLocation()));
    }

    public static void tickAll() {
        if (pending.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Pending>> iterator = pending.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Pending> entry = iterator.next();
            iterator.remove();
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null || !CurseQueue.has(player, CurseKind.DOOR_STUCK)) {
                continue;
            }
            Pending close = entry.getValue();
            Block block = close.world.getBlockAt(close.location);
            if (!WoodBlocks.isWoodenDoor(block.getBlockData())
                    || !(block.getBlockData() instanceof Openable openable)
                    || !openable.isOpen()) {
                continue;
            }
            WoodBlocks.setWoodenDoorOpen(block, false);
            float pitch = 0.9f + ThreadLocalRandom.current().nextFloat() * 0.1f;
            close.world.playSound(block.getLocation(), WoodBlocks.door(block.getType(), false), 1.0f, pitch);
            CurseQueue.clear(player, CurseKind.DOOR_STUCK);
        }
    }

    public static void clear() {
        pending.clear();
    }

    private record Pending(World world, Location location) {
        private Pending(World world, Location location) {
            this.world = world;
            this.location = location.clone();
        }
    }
}
