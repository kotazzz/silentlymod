package dev.silently.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

public final class PlaceSense {
    public static final float LOOK_UP_PITCH = -25.0F;

    private PlaceSense() {
    }

    public static boolean lookingUp(ServerPlayer player) {
        return player.getXRot() < LOOK_UP_PITCH;
    }

    public static boolean underRoof(ServerPlayer player) {
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        for (int step = 1; step <= 8; step++) {
            BlockPos pos = eye.above(step);
            if (!player.serverLevel().isLoaded(pos)) {
                return false;
            }
            BlockState state = player.serverLevel().getBlockState(pos);
            if (state.canOcclude()) {
                return true;
            }
        }
        return false;
    }

    public static boolean highAndBright(ServerPlayer player) {
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        return player.getY() >= player.serverLevel().getSeaLevel()
                && player.serverLevel().getBrightness(LightLayer.SKY, eye) >= 12;
    }

    public static boolean lowAndDark(ServerPlayer player) {
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        return player.getY() < 48.0 && player.serverLevel().getMaxLocalRawBrightness(eye) <= 4;
    }

    public static boolean darkOrNight(ServerPlayer player) {
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        return player.serverLevel().isNight() || player.serverLevel().getMaxLocalRawBrightness(eye) <= 7;
    }

    public static boolean hungry(ServerPlayer player) {
        return player.getFoodData().getFoodLevel() <= 14;
    }

    public static boolean walking(ServerPlayer player) {
        if (!player.onGround()) {
            return false;
        }
        double dx = player.getDeltaMovement().x;
        double dz = player.getDeltaMovement().z;
        return dx * dx + dz * dz > 0.008;
    }
}
