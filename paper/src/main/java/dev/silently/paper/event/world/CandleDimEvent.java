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

public final class CandleDimEvent implements AmbientEvent {
    public static final String ID = "candle_dim";
    public static final int RADIUS = 12;
    public static final int DIM_TICKS = 20 * 5;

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
        Location pos = BlockSearch.nearest(player.getWorld(), player.getLocation(), RADIUS, CandleDimEvent::litCandle);
        if (pos == null || TimedBlockSession.isTracked(player.getWorld(), pos)) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.candle_dim.failure", RADIUS));
        }
        Block block = pos.getBlock();
        Lightable original = (Lightable) block.getBlockData().clone();
        Lightable unlit = (Lightable) original.clone();
        unlit.setLit(false);
        block.setBlockData(unlit);
        player.getWorld().playSound(pos, Sound.BLOCK_CANDLE_EXTINGUISH, 0.8f, 1.0f);
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.candle_dim.success", pos.getBlockX(), pos.getBlockY(), pos.getBlockZ()),
                new TimedBlockSession(
                        ID,
                        player.getWorld(),
                        player.getUniqueId(),
                        pos,
                        original,
                        unlit,
                        player.getWorld().getGameTime() + DIM_TICKS,
                        true,
                        0.0,
                        false,
                        "commands.silently.scheduler.candle_dim"
                )
        );
    }

    private static boolean litCandle(Block block) {
        return Tag.CANDLES.isTagged(block.getType())
                && !Tag.CANDLE_CAKES.isTagged(block.getType())
                && block.getBlockData() instanceof Lightable lightable
                && lightable.isLit();
    }
}
