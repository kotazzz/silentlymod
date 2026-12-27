package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;

import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.BlockSearch;
import dev.silently.paper.world.PlaceSense;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.entity.Player;

import java.util.Set;

public final class GrazedGrassEvent implements AmbientEvent {
    public static final String ID = "grazed";

    private static final Set<Material> DIRT_LIKE = Set.of(
            Material.DIRT,
            Material.GRASS_BLOCK,
            Material.DIRT_PATH,
            Material.PODZOL,
            Material.MYCELIUM,
            Material.ROOTED_DIRT,
            Material.COARSE_DIRT
    );

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public boolean canAmbient(Player player) {
        if (!PlaceSense.walking(player)) {
            return false;
        }
        Material below = player.getLocation().getBlock().getRelative(BlockFace.DOWN).getType();
        return DIRT_LIKE.contains(below);
    }

    @Override
    public TriggerResult trigger(Player player) {
        Location grass = BlockSearch.nearest(
                player.getWorld(),
                player.getLocation(),
                4,
                block -> block.getType() == Material.GRASS_BLOCK
        );
        if (grass == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.grazed.failure"));
        }
        Block grassBlock = grass.getBlock();
        Block above = grassBlock.getRelative(BlockFace.UP);
        Material plant = above.getType();
        if (plant == Material.SHORT_GRASS) {
            above.setType(Material.AIR);
        } else if (plant == Material.TALL_GRASS && above.getBlockData() instanceof Bisected bisected) {
            Block lower = bisected.getHalf() == Bisected.Half.BOTTOM ? above : above.getRelative(BlockFace.DOWN);
            lower.setType(Material.AIR);
            Block upper = lower.getRelative(BlockFace.UP);
            if (upper.getType() == Material.TALL_GRASS) {
                upper.setType(Material.AIR);
            }
        }
        grassBlock.getWorld().playEffect(grass, org.bukkit.Effect.STEP_SOUND, grassBlock.getType());
        grassBlock.setType(Material.DIRT);
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.grazed.success",
                grass.getBlockX(),
                grass.getBlockY(),
                grass.getBlockZ()
        ));
    }
}