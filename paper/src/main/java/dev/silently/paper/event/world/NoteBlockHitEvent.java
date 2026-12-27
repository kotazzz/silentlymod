package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.entity.Player;

public final class NoteBlockHitEvent implements AmbientEvent {
    public static final String ID = "note_block";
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
        Location pos = findIndoor(player);
        if (pos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.note_block.failure", RADIUS));
        }
        if (pos.getBlock().getBlockData() instanceof NoteBlock note) {
            player.getWorld().playNote(pos, note.getInstrument(), note.getNote());
        }
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.note_block.success",
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }

    private static Location findIndoor(Player player) {
        World world = player.getWorld();
        Location origin = player.getLocation();
        int radiusSqr = RADIUS * RADIUS;
        Location best = null;
        int bestDistance = Integer.MAX_VALUE;
        int ox = origin.getBlockX();
        int oy = origin.getBlockY();
        int oz = origin.getBlockZ();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (!world.isChunkLoaded((ox + dx) >> 4, (oz + dz) >> 4)) {
                    continue;
                }
                for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                    int distance = dx * dx + dy * dy + dz * dz;
                    if (distance == 0 || distance > radiusSqr || distance >= bestDistance) {
                        continue;
                    }
                    Block block = world.getBlockAt(ox + dx, oy + dy, oz + dz);
                    if (block.getType() != Material.NOTE_BLOCK || hasOpenSky(world, block)) {
                        continue;
                    }
                    best = block.getLocation();
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    private static boolean hasOpenSky(World world, Block block) {
        for (int y = block.getY() + 1; y < world.getMaxHeight(); y++) {
            if (world.getBlockAt(block.getX(), y, block.getZ()).getType().isOccluding()) {
                return false;
            }
        }
        return true;
    }
}
