package dev.silently.session;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TimedBlockSession implements ActiveSession {
    public static final double LOOK_DISTANCE = 12.0;

    private static final Map<Place, TimedBlockSession> active = new HashMap<>();

    private final String eventId;
    private final ServerLevel level;
    private final UUID playerId;
    private final BlockPos pos;
    private final BlockState original;
    private final BlockState expected;
    private final long endTick;
    private final boolean restore;
    private final double approachDistance;
    private final boolean vanishOnLook;
    private final String statusKey;
    private final Place place;
    private boolean consumed;
    private boolean finished;

    public TimedBlockSession(
            String eventId,
            ServerLevel level,
            UUID playerId,
            BlockPos pos,
            BlockState original,
            BlockState expected,
            long endTick,
            boolean restore,
            double approachDistance,
            boolean vanishOnLook,
            String statusKey
    ) {
        this.eventId = eventId;
        this.level = level;
        this.playerId = playerId;
        this.pos = pos.immutable();
        this.original = original;
        this.expected = expected;
        this.endTick = endTick;
        this.restore = restore;
        this.approachDistance = approachDistance;
        this.vanishOnLook = vanishOnLook;
        this.statusKey = statusKey;
        this.place = new Place(level.dimension(), this.pos);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(TimedBlockSession::onBreak);
    }

    public static boolean isTracked(ServerLevel level, BlockPos pos) {
        return active.containsKey(new Place(level.dimension(), pos));
    }

    @Override
    public String eventId() {
        return eventId;
    }

    @Override
    public UUID playerId() {
        return playerId;
    }

    @Override
    public boolean replacesPrevious() {
        return false;
    }

    @Override
    public void onStart() {
        active.put(place, this);
    }

    @Override
    public void onStop() {
        active.remove(place, this);
        if (restore && !consumed) {
            restore();
        }
    }

    @Override
    public void tick() {
        if (finished) {
            return;
        }
        if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null) {
            BlockState state = level.getBlockState(pos);
            if (!sameBlock(state, expected)) {
                consumed = true;
                finished = true;
                return;
            }
        }
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
        if (player != null && player.level() == level) {
            if (approachDistance > 0.0 && player.distanceToSqr(Vec3.atCenterOf(pos)) <= approachDistance * approachDistance) {
                finished = true;
                return;
            }
            if (vanishOnLook && lookingAt(player)) {
                finished = true;
                return;
            }
        }
        if (level.getGameTime() >= endTick) {
            finished = true;
        }
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public void appendStatus(List<Component> lines) {
        if (statusKey == null) {
            return;
        }
        lines.add(Component.translatable(
                statusKey,
                playerName(),
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }

    private boolean lookingAt(ServerPlayer player) {
        HitResult hit = player.pick(LOOK_DISTANCE, 1.0F, false);
        if (hit.getType() == HitResult.Type.BLOCK && ((BlockHitResult) hit).getBlockPos().equals(pos)) {
            return true;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 toward = Vec3.atCenterOf(pos).subtract(eye);
        if (toward.lengthSqr() < 1.0E-4) {
            return true;
        }
        return toward.normalize().dot(look) > 0.92 && toward.length() <= LOOK_DISTANCE;
    }

    private void restore() {
        if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
            level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        }
        BlockState state = level.getBlockState(pos);
        if (sameBlock(state, expected)) {
            level.setBlock(pos, original, Block.UPDATE_ALL);
        }
    }

    private static boolean sameBlock(BlockState current, BlockState expected) {
        return current.getBlock() == expected.getBlock()
                && current.getValues().equals(expected.getValues());
    }

    private Component playerName() {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
        if (player == null) {
            return Component.translatable("commands.silently.scheduler.offline", playerId.toString());
        }
        return player.getDisplayName();
    }

    private static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        TimedBlockSession session = active.get(new Place(level.dimension(), event.getPos()));
        if (session == null) {
            return;
        }
        session.consumed = true;
        session.finished = true;
    }

    private record Place(ResourceKey<Level> dimension, BlockPos pos) {
    }
}
