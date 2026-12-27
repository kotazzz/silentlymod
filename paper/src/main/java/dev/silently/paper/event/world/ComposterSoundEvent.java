package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.BlockSearch;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class ComposterSoundEvent implements AmbientEvent {
    public static final String ID = "composter";
    public static final int RADIUS = 12;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Location pos = BlockSearch.nearest(
                player.getWorld(),
                player.getLocation(),
                RADIUS,
                block -> block.getType() == Material.COMPOSTER
        );
        if (pos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.composter.failure", RADIUS));
        }
        float pitch = 0.9f + ThreadLocalRandom.current().nextFloat() * 0.1f;
        player.getWorld().playSound(pos, Sound.BLOCK_COMPOSTER_FILL_SUCCESS, 1.0f, pitch);
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.composter.success",
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }
}
