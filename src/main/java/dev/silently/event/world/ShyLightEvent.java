package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.LightSpots;
import dev.silently.session.TimedBlockSession;
import dev.silently.world.PlaceSense;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;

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
    public boolean canAmbient(ServerPlayer player) {
        return PlaceSense.darkOrNight(player);
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        int light = 8 + player.getRandom().nextInt(5);
        BlockPos pos = LightSpots.placeNearby(level, player, light, 4.0, 10.0);
        if (pos == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.shy_light.failure"));
        }
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.shy_light.success", light, pos.getX(), pos.getY(), pos.getZ()),
                new TimedBlockSession(
                        ID,
                        level,
                        player.getUUID(),
                        pos,
                        Blocks.AIR.defaultBlockState(),
                        Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, light).setValue(LightBlock.WATERLOGGED, false),
                        level.getGameTime() + LIFE_TICKS,
                        true,
                        APPROACH,
                        true,
                        "commands.silently.scheduler.shy_light"
                )
        );
    }
}
