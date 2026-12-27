package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.BlockSearch;
import dev.silently.paper.world.WoodBlocks;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.data.Powerable;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class SwitchSoundEvent implements AmbientEvent {
    public static final String ID = "switch_sound";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 11;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 6;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Location[] found = BlockSearch.nearestPair(
                player.getWorld(),
                player.getLocation(),
                16,
                block -> WoodBlocks.isButton(block.getBlockData()),
                block -> WoodBlocks.isLever(block.getBlockData())
        );
        Location button = found[0];
        Location lever = found[1];
        if (button == null && lever == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.switch_sound.failure"));
        }
        boolean useButton = button != null && (lever == null || ThreadLocalRandom.current().nextBoolean());
        if (useButton) {
            Block block = button.getBlock();
            Sound sound = WoodBlocks.buttonClick(block.getType());
            player.getWorld().playSound(button, sound, SoundCategory.BLOCKS, 0.3F, 0.6F);
            return TriggerResult.ok(PluginLang.translatableArgs(
                    "commands.silently.event.switch_sound.success",
                    button.getBlockX(),
                    button.getBlockY(),
                    button.getBlockZ()
            ));
        }
        Block block = lever.getBlock();
        float pitch = 0.6F;
        if (block.getBlockData() instanceof Powerable powerable && powerable.isPowered()) {
            pitch = 0.5F;
        }
        player.getWorld().playSound(lever, Sound.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.3F, pitch);
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.switch_sound.success",
                lever.getBlockX(),
                lever.getBlockY(),
                lever.getBlockZ()
        ));
    }
}