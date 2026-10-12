package dev.silently.session;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MobStareSession implements ActiveSession {
    private static final Map<Integer, MobStareSession> byMobId = new HashMap<>();

    private final ServerLevel level;
    private final ServerPlayer player;
    private final int[] mobIds;
    private final long endTick;
    private final double radiusSqr;
    private boolean stopped;

    public MobStareSession(ServerLevel level, ServerPlayer player, int[] mobIds, long endTick, double radius) {
        this.level = level;
        this.player = player;
        this.mobIds = mobIds;
        this.endTick = endTick;
        this.radiusSqr = radius * radius;
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MobStareSession::onEntityTick);
    }

    @Override
    public String eventId() {
        return "stare";
    }

    @Override
    public UUID playerId() {
        return player.getUUID();
    }

    @Override
    public void onStart() {
        for (int mobId : mobIds) {
            byMobId.put(mobId, this);
        }
    }

    @Override
    public void onStop() {
        if (stopped) {
            return;
        }
        stopped = true;
        for (int mobId : mobIds) {
            byMobId.remove(mobId, this);
        }
    }

    @Override
    public boolean isFinished() {
        return stopped
                || level.getServer().getTickCount() >= endTick
                || player.isRemoved()
                || !player.isAlive()
                || player.level() != level;
    }

    @Override
    public void appendStatus(List<Component> lines) {
        Component playerName = player.isRemoved()
                ? Component.translatable("commands.silently.scheduler.offline", player.getUUID().toString())
                : player.getDisplayName();
        int seconds = remainingSeconds();
        boolean any = false;
        for (int mobId : mobIds) {
            Entity entity = level.getEntity(mobId);
            if (!(entity instanceof Mob mob) || !mob.isAlive() || mob.distanceToSqr(player) > radiusSqr) {
                continue;
            }
            BlockPos pos = mob.blockPosition();
            lines.add(Component.translatable(
                    "commands.silently.scheduler.stare.target",
                    playerName,
                    mob.getDisplayName(),
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    seconds
            ));
            any = true;
        }
        if (!any) {
            lines.add(Component.translatable("commands.silently.scheduler.stare.none", playerName, seconds));
        }
    }

    private int remainingSeconds() {
        long ticks = endTick - level.getServer().getTickCount();
        if (ticks <= 0) {
            return 0;
        }
        return (int) ((ticks + 19) / 20);
    }

    private static void onEntityTick(EntityTickEvent.Post event) {
        if (byMobId.isEmpty()) {
            return;
        }
        Entity entity = event.getEntity();
        if (entity.level().isClientSide() || !(entity instanceof Mob mob)) {
            return;
        }
        MobStareSession session = byMobId.get(mob.getId());
        if (session == null || session.stopped) {
            return;
        }
        session.look(mob);
    }

    private void look(Mob mob) {
        if (stopped || level.getServer().getTickCount() >= endTick) {
            return;
        }
        if (mob.level() != level || !mob.isAlive() || player.isRemoved() || player.level() != level) {
            return;
        }
        if (mob.distanceToSqr(player) > radiusSqr) {
            return;
        }
        double dx = player.getX() - mob.getX();
        double dy = player.getEyeY() - mob.getEyeY();
        double dz = player.getZ() - mob.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = Mth.clamp((float) (-(Mth.atan2(dy, horizontal) * Mth.RAD_TO_DEG)), -90.0F, 90.0F);
        mob.setYRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
        mob.setXRot(pitch);
    }
}
