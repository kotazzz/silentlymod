package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.BlockSearch;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class ChestLidEvent implements AmbientEvent {
    public static final String ID = "chest_lid";
    public static final int RADIUS = 12;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 3;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Location pos = BlockSearch.nearest(player.getWorld(), player.getLocation(), RADIUS, block -> {
            Material type = block.getType();
            if (type != Material.CHEST && type != Material.TRAPPED_CHEST) {
                return false;
            }
            return !(block.getState() instanceof Chest chest) || !chest.isOpen();
        });
        if (pos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.chest_lid.failure", RADIUS));
        }
        float pitch = 0.9f + ThreadLocalRandom.current().nextFloat() * 0.1f;
        player.getWorld().playSound(pos, Sound.BLOCK_CHEST_OPEN, 0.5f, pitch);
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.chest_lid.success",
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }
}
