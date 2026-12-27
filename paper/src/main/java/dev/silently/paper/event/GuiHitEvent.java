package dev.silently.paper.event;

import dev.silently.paper.PluginLang;

import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class GuiHitEvent implements AmbientEvent {
    public static final String ID = "hit";
    public static final double STRENGTH = 0.4;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(Player player) {
        strike(player);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.hit.success", player.displayName()));
    }

    private static void strike(Player player) {
        double yawRad = Math.toRadians(player.getLocation().getYaw());
        double x = -Math.sin(yawRad);
        double z = Math.cos(yawRad);
        Vector velocity = player.getVelocity();
        velocity.add(new Vector(x * STRENGTH, 0.0, z * STRENGTH));
        player.setVelocity(velocity);
        player.playHurtAnimation((float) Math.toDegrees(Math.atan2(-x, z)));
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_HURT, 1.0f, 1.0f);
    }
}