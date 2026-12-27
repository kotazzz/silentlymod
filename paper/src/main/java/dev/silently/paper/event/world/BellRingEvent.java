package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.BlockSearch;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class BellRingEvent implements AmbientEvent {
    public static final String ID = "bell";
    public static final int RADIUS = 16;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 1;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 40;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Location pos = BlockSearch.nearest(
                player.getWorld(),
                player.getLocation(),
                RADIUS,
                block -> block.getType() == Material.BELL
        );
        if (pos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.bell.failure", RADIUS));
        }
        player.getWorld().playSound(pos, Sound.BLOCK_BELL_USE, 2.0f, 1.0f);
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.bell.success",
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }
}
