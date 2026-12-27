package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.query.LightSpots;
import dev.silently.paper.session.TimedBlockSession;
import dev.silently.paper.world.PlaceSense;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.type.Light;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class ShyLightEvent implements AmbientEvent {
    public static final String ID = "shy_light";
    public static final int LIFE_TICKS = 20 * 12;
    public static final double APPROACH = 3.0;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 5;
    }

    @Override
    public boolean canAmbient(Player player) {
        return PlaceSense.darkOrNight(player);
    }

    @Override
    public TriggerResult trigger(Player player) {
        int light = 8 + ThreadLocalRandom.current().nextInt(5);
        Location pos = LightSpots.placeNearby(player, light, 4.0, 10.0);
        if (pos == null) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.shy_light.failure"));
        }
        Light expected = (Light) Bukkit.createBlockData(Material.LIGHT);
        expected.setLevel(light);
        return TriggerResult.ok(
                PluginLang.translatableArgs(
                        "commands.silently.event.shy_light.success",
                        light,
                        pos.getBlockX(),
                        pos.getBlockY(),
                        pos.getBlockZ()
                ),
                new TimedBlockSession(
                        ID,
                        player.getWorld(),
                        player.getUniqueId(),
                        pos,
                        Bukkit.createBlockData(Material.AIR),
                        expected,
                        player.getWorld().getGameTime() + LIFE_TICKS,
                        true,
                        APPROACH,
                        true,
                        "commands.silently.scheduler.shy_light"
                )
        );
    }
}
