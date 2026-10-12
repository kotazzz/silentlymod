package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.session.ActiveSession;
import dev.silently.world.PlaceSense;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public final class GhostLightEvent implements AmbientEvent {
    public static final String ID = "ghost_light";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 7;
    }

    @Override
    public boolean canAmbient(ServerPlayer player) {
        return PlaceSense.lowAndDark(player);
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        BlockPos placed = null;
        int light = 1 + player.getRandom().nextInt(4);
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = player.getRandom().nextDouble() * Mth.TWO_PI;
            double distance = 4.0 + player.getRandom().nextDouble() * 6.0;
            Vec3 point = new Vec3(
                    player.getX() + Math.cos(angle) * distance,
                    player.getY() + player.getRandom().nextInt(3) - 1,
                    player.getZ() + Math.sin(angle) * distance
            );
            Vec3 toward = point.subtract(eye).normalize();
            if (toward.dot(look) > 0.35) {
                continue;
            }
            BlockPos pos = BlockPos.containing(point);
            if (!level.isLoaded(pos) || !level.getBlockState(pos).isAir()) {
                continue;
            }
            BlockState state = Blocks.LIGHT.defaultBlockState()
                    .setValue(LightBlock.LEVEL, light)
                    .setValue(LightBlock.WATERLOGGED, false);
            level.setBlock(pos, state, Block.UPDATE_ALL);
            placed = pos.immutable();
            break;
        }
        if (placed == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.ghost_light.failure"));
        }
        long end = level.getGameTime() + 20L * (30 + player.getRandom().nextInt(21));
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.ghost_light.success", light, placed.getX(), placed.getY(), placed.getZ()),
                new GhostLightSession(level, player.getUUID(), placed, light, end)
        );
    }

    private static final class GhostLightSession implements ActiveSession {
        private final ServerLevel level;
        private final UUID playerId;
        private final BlockPos pos;
        private final int light;
        private final long endTick;

        private GhostLightSession(ServerLevel level, UUID playerId, BlockPos pos, int light, long endTick) {
            this.level = level;
            this.playerId = playerId;
            this.pos = pos;
            this.light = light;
            this.endTick = endTick;
        }

        @Override
        public String eventId() {
            return ID;
        }

        @Override
        public UUID playerId() {
            return playerId;
        }

        @Override
        public void onStart() {
        }

        @Override
        public void onStop() {
            remove();
        }

        @Override
        public boolean isFinished() {
            return level.getGameTime() >= endTick;
        }

        @Override
        public void appendStatus(List<Component> lines) {
            lines.add(Component.translatable(
                    "commands.silently.scheduler.ghost_light",
                    playerName(),
                    pos.getX(),
                    pos.getY(),
                    pos.getZ()
            ));
        }

        private void remove() {
            if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
                level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
            }
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.LIGHT) && state.getValue(LightBlock.LEVEL) == light) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }

        private Component playerName() {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
            if (player == null) {
                return Component.translatable("commands.silently.scheduler.offline", playerId.toString());
            }
            return player.getDisplayName();
        }
    }
}
