package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.BlockSearch;
import dev.silently.paper.session.TimedBlockSession;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.Player;

public final class CampfireEvent implements AmbientEvent {
    public static final String ID = "campfire";
    public static final int RADIUS = 16;
    public static final int RELIGHT_TICKS = 20 * 6;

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
        Location pos = BlockSearch.nearest(player.getWorld(), player.getLocation(), RADIUS, CampfireEvent::litCampfire);
        if (pos == null || TimedBlockSession.isTracked(player.getWorld(), pos) || anyoneNearby(pos)) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.campfire.failure", RADIUS));
        }
        Block block = pos.getBlock();
        Lightable original = (Lightable) block.getBlockData().clone();
        Lightable unlit = (Lightable) original.clone();
        unlit.setLit(false);
        block.setBlockData(unlit);
        player.getWorld().playSound(pos, Sound.BLOCK_FIRE_EXTINGUISH, 0.6f, 1.0f);
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.campfire.success", pos.getBlockX(), pos.getBlockY(), pos.getBlockZ()),
                new TimedBlockSession(
                        ID,
                        player.getWorld(),
                        player.getUniqueId(),
                        pos,
                        original,
                        unlit,
                        player.getWorld().getGameTime() + RELIGHT_TICKS,
                        true,
                        0.0,
                        false,
                        "commands.silently.scheduler.campfire"
                )
        );
    }

    private static boolean litCampfire(Block block) {
        return Tag.CAMPFIRES.isTagged(block.getType())
                && block.getBlockData() instanceof Lightable lightable
                && lightable.isLit();
    }

    private static boolean anyoneNearby(Location pos) {
        return !pos.getWorld().getNearbyPlayers(pos.clone().add(0.5, 0.5, 0.5), 8.0).isEmpty();
    }
}
