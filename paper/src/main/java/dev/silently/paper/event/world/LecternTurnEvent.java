package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.NearbyBlockEntities;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Lectern;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

public final class LecternTurnEvent implements AmbientEvent {
    public static final String ID = "lectern";
    public static final int RADIUS = 16;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 4;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Lectern lectern = NearbyBlockEntities.findNearest(
                player.getWorld(),
                player.getLocation(),
                RADIUS,
                Lectern.class,
                LecternTurnEvent::canAdvance
        );
        if (lectern == null || !canAdvance(lectern)) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.lectern.failure", RADIUS));
        }
        lectern.setPage(lectern.getPage() + 1);
        lectern.update();
        Location pos = lectern.getLocation();
        player.getWorld().playSound(pos, Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.0f);
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.lectern.success",
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }

    private static boolean canAdvance(Lectern lectern) {
        if (lectern == null) {
            return false;
        }
        ItemStack book = lectern.getInventory().getItem(0);
        if (book == null || !(book.getItemMeta() instanceof BookMeta meta)) {
            return false;
        }
        int pages = meta.getPageCount();
        return pages > 1 && lectern.getPage() < pages - 1;
    }
}
