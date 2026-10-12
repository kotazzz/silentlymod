package dev.silently.query;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class NearbyMobs {
    private NearbyMobs() {
    }

    public static List<Mob> find(ServerLevel level, ServerPlayer player, double radius, int limit) {
        double radiusSqr = radius * radius;
        AABB area = player.getBoundingBox().inflate(radius);
        List<Mob> found = new ArrayList<>(level.getEntitiesOfClass(
                Mob.class,
                area,
                mob -> mob.isAlive() && mob.distanceToSqr(player) <= radiusSqr
        ));
        if (found.size() > limit) {
            found.sort(Comparator.comparingDouble(mob -> mob.distanceToSqr(player)));
            return new ArrayList<>(found.subList(0, limit));
        }
        return found;
    }
}
