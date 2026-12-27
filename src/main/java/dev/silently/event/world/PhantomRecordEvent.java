package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.query.NearbyJukeboxes;
import dev.silently.session.PhantomRecordSession;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;

public final class PhantomRecordEvent implements AmbientEvent {
    public static final String ID = "phantom_record";
    public static final int RADIUS = 32;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 3;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        JukeboxBlockEntity jukebox = NearbyJukeboxes.findIdleIndoors(
                level,
                player.blockPosition(),
                RADIUS,
                pos -> PhantomRecordSession.isTracked(level, pos)
        );
        if (jukebox == null) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.phantom_record.failure", RADIUS));
        }
        BlockPos pos = jukebox.getBlockPos().immutable();
        jukebox.setTheItem(new ItemStack(Items.MUSIC_DISC_13));
        return TriggerResult.ok(
                Component.translatable("commands.silently.event.phantom_record.success", pos.getX(), pos.getY(), pos.getZ()),
                new PhantomRecordSession(level, player.getUUID(), pos)
        );
    }
}
