package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.NearbyJukeboxes;
import dev.silently.paper.session.PhantomRecordSession;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Jukebox;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class PhantomRecordEvent implements AmbientEvent {
    public static final String ID = "phantom_record";
    public static final int RADIUS = 32;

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
        Location jukeboxPos = NearbyJukeboxes.findIdleIndoors(
                player.getWorld(),
                player.getLocation(),
                RADIUS,
                pos -> PhantomRecordSession.isTracked(player.getWorld(), pos)
        );
        if (jukeboxPos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.phantom_record.failure", RADIUS));
        }
        if (jukeboxPos.getBlock().getState() instanceof Jukebox jukebox) {
            jukebox.setRecord(new ItemStack(Material.MUSIC_DISC_13));
            jukebox.update(true, false);
        }
        return TriggerResult.ok(
                PluginLang.translatableArgs(
                        "commands.silently.event.phantom_record.success",
                        jukeboxPos.getBlockX(),
                        jukeboxPos.getBlockY(),
                        jukeboxPos.getBlockZ()
                ),
                new PhantomRecordSession(player.getWorld(), player.getUniqueId(), jukeboxPos)
        );
    }
}