package dev.silently.paper.event;

import dev.silently.paper.PluginLang;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class HotbarNudgeEvent implements AmbientEvent {
    public static final String ID = "hotbar_nudge";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(Player player) {
        PlayerInventory inventory = player.getInventory();
        List<Integer> sources = new ArrayList<>();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack != null && !stack.getType().isAir()) {
                sources.add(slot);
            }
        }
        if (sources.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.hotbar_nudge.failure"));
        }
        int source = sources.get(ThreadLocalRandom.current().nextInt(sources.size()));
        int destination = source + (ThreadLocalRandom.current().nextBoolean() ? 1 : -1);
        if (destination < 0) {
            destination = 1;
        } else if (destination >= 9) {
            destination = 7;
        }
        ItemStack moving = inventory.getItem(source);
        ItemStack displaced = inventory.getItem(destination);
        ItemStack movingCopy = moving == null ? null : moving.clone();
        ItemStack displacedCopy = displaced == null || displaced.getType().isAir() ? null : displaced.clone();
        inventory.setItem(source, displacedCopy);
        inventory.setItem(destination, movingCopy);
        player.updateInventory();
        if (movingCopy == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.hotbar_nudge.failure"));
        }
        if (displacedCopy == null) {
            return TriggerResult.ok(PluginLang.translatableArgs(
                    "commands.silently.event.hotbar_nudge.success",
                    PluginLang.translatableArgs(movingCopy.getType().translationKey()),
                    source,
                    destination
            ));
        }
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.hotbar_nudge.swapped",
                PluginLang.translatableArgs(movingCopy.getType().translationKey()),
                source,
                PluginLang.translatableArgs(displacedCopy.getType().translationKey()),
                destination
        ));
    }
}
