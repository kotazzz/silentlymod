package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.BlockSearch;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.entity.Player;

public final class MinecartSoundEvent implements AmbientEvent {
    public static final String ID = "minecart";
    public static final int RADIUS = 16;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 5;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Location pos = BlockSearch.nearest(
                player.getWorld(),
                player.getLocation(),
                RADIUS,
                block -> Tag.RAILS.isTagged(block.getType())
        );
        if (pos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.minecart.failure", RADIUS));
        }
        player.getWorld().playSound(pos, Sound.ENTITY_MINECART_RIDING, 0.8f, 1.0f);
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.minecart.success",
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }
}
