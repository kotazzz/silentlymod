package dev.silently.event;

import dev.silently.query.NearbyMobs;
import dev.silently.session.MobStareSession;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

import java.util.List;

public final class MobStareEvent implements AmbientEvent {
    public static final String ID = "stare";
    public static final double RADIUS = 8.0;
    public static final int MIN_SECONDS = 10;
    public static final int MAX_SECONDS = 60;
    public static final int MAX_MOBS = 24;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<Mob> mobs = NearbyMobs.find(level, player, RADIUS, MAX_MOBS);
        if (mobs.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.stare.failure", (int) RADIUS));
        }
        int seconds = Mth.nextInt(player.getRandom(), MIN_SECONDS, MAX_SECONDS);
        int[] ids = new int[mobs.size()];
        for (int i = 0; i < mobs.size(); i++) {
            ids[i] = mobs.get(i).getId();
        }
        long endTick = level.getServer().getTickCount() + seconds * 20L;
        MobStareSession session = new MobStareSession(level, player, ids, endTick, RADIUS);
        return TriggerResult.ok(
                Component.translatable(
                        "commands.silently.event.stare.success",
                        mobs.size(),
                        player.getDisplayName(),
                        seconds
                ),
                session
        );
    }
}
