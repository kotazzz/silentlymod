package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;

import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.BlockSearch;
import dev.silently.paper.world.WoodBlocks;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Openable;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class DoorSoundEvent implements AmbientEvent {
    public static final String ID = "door_sound";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 12;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 6;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Location pos = BlockSearch.nearest(
                player.getWorld(),
                player.getLocation(),
                12,
                block -> WoodBlocks.isWoodenPassage(block.getBlockData())
        );
        if (pos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.door_sound.failure"));
        }
        BlockData data = pos.getBlock().getBlockData();
        boolean open = !(data instanceof Openable openable) || !openable.isOpen();
        Sound sound = pos.getBlock().getType().name().contains("TRAPDOOR")
                ? WoodBlocks.trapdoor(pos.getBlock().getType(), open)
                : WoodBlocks.door(pos.getBlock().getType(), open);
        float pitch = ThreadLocalRandom.current().nextFloat() * 0.1f + 0.9f;
        player.getWorld().playSound(pos, sound, 1.0f, pitch);
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.door_sound.success",
                pos.getBlockX(),
                pos.getBlockY(),
                pos.getBlockZ()
        ));
    }
}