package dev.silently.event.player;

import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.network.ClientCuePayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class BedWatchedEvent implements AmbientEvent {
    public static final String ID = "bed";
    public static final int OVERLAY_TICKS = 45;

    static {
        NeoForge.EVENT_BUS.addListener(BedWatchedEvent::onUse);
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 6;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        CurseQueue.arm(player, CurseKind.BED);
        return TriggerResult.ok(Component.translatable("commands.silently.event.bed.success"));
    }

    private static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(event.getLevel().getBlockState(event.getPos()).getBlock() instanceof BedBlock)) {
            return;
        }
        if (!CurseQueue.has(player, CurseKind.BED)) {
            return;
        }
        if (player.distanceToSqr(event.getPos().getCenter()) > 36.0) {
            return;
        }
        if (CurseQueue.stage(player, CurseKind.BED) >= 1) {
            CurseQueue.clear(player, CurseKind.BED);
            return;
        }
        event.setCanceled(true);
        event.setUseBlock(TriState.FALSE);
        event.setUseItem(TriState.FALSE);
        CurseQueue.setStage(player, CurseKind.BED, 1);
        player.displayClientMessage(Component.translatable("event.silently.bed.watched"), true);
        PacketDistributor.sendToPlayer(player, new ClientCuePayload("overlay", Integer.toString(OVERLAY_TICKS)));
    }
}
