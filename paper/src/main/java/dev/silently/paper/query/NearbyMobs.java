package dev.silently.paper.query;

import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class NearbyMobs {
    private NearbyMobs() {
    }

    public static List<LivingEntity> find(Player player, double radius, int limit) {
        double radiusSqr = radius * radius;
        List<LivingEntity> found = new ArrayList<>();
        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }
            if (living instanceof Player || living instanceof ArmorStand) {
                continue;
            }
            if (!living.isValid() || living.isDead()) {
                continue;
            }
            if (living.getLocation().distanceSquared(player.getLocation()) > radiusSqr) {
                continue;
            }
            found.add(living);
        }
        if (found.size() > limit) {
            found.sort(Comparator.comparingDouble(entity -> entity.getLocation().distanceSquared(player.getLocation())));
            return new ArrayList<>(found.subList(0, limit));
        }
        return found;
    }
}