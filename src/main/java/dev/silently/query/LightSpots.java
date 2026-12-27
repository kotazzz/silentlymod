package dev.silently.query;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class LightSpots {
    private LightSpots() {
    }

    public static int randomGhostLevel(ServerPlayer player) {
        return 1 + player.getRandom().nextInt(4);
    }

    public static BlockPos placeBehindLook(ServerLevel level, ServerPlayer player, int light) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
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
            if (place(level, pos, light)) {
                return pos.immutable();
            }
        }
        return null;
    }

    public static BlockPos placeNearby(ServerLevel level, ServerPlayer player, int light, double minDistance, double maxDistance) {
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = player.getRandom().nextDouble() * Mth.TWO_PI;
            double distance = minDistance + player.getRandom().nextDouble() * Math.max(0.1, maxDistance - minDistance);
            BlockPos pos = BlockPos.containing(
                    player.getX() + Math.cos(angle) * distance,
                    player.getY() + player.getRandom().nextInt(3) - 1,
                    player.getZ() + Math.sin(angle) * distance
            );
            if (place(level, pos, light)) {
                return pos.immutable();
            }
        }
        return null;
    }

    public static boolean place(ServerLevel level, BlockPos pos, int light) {
        if (!level.isLoaded(pos) || !level.getBlockState(pos).isAir()) {
            return false;
        }
        BlockState state = Blocks.LIGHT.defaultBlockState()
                .setValue(LightBlock.LEVEL, light)
                .setValue(LightBlock.WATERLOGGED, false);
        level.setBlock(pos, state, Block.UPDATE_ALL);
        return true;
    }

    public static void remove(ServerLevel level, BlockPos pos, int light) {
        if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
            level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        }
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.LIGHT) && state.getValue(LightBlock.LEVEL) == light) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }
}
