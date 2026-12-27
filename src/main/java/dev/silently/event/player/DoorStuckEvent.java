package dev.silently.event.player;

import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.world.WoodBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class DoorStuckEvent implements AmbientEvent {
    public static final String ID = "door_stuck";
    private static final Map<UUID, Pending> pending = new HashMap<>();

    static {
        NeoForge.EVENT_BUS.addListener(DoorStuckEvent::onUse);
        NeoForge.EVENT_BUS.addListener(DoorStuckEvent::onTick);
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 5;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        CurseQueue.arm(player, CurseKind.DOOR_STUCK);
        return TriggerResult.ok(Component.translatable("commands.silently.event.door_stuck.success"));
    }

    private static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!CurseQueue.has(player, CurseKind.DOOR_STUCK)) {
            return;
        }
        BlockState state = level.getBlockState(event.getPos());
        if (!WoodBlocks.isWoodenDoor(state)) {
            return;
        }
        pending.put(player.getUUID(), new Pending(level, event.getPos().immutable()));
    }

    private static void onTick(ServerTickEvent.Post event) {
        if (pending.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Pending>> iterator = pending.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Pending> entry = iterator.next();
            iterator.remove();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null || !CurseQueue.has(player, CurseKind.DOOR_STUCK)) {
                continue;
            }
            Pending close = entry.getValue();
            BlockState state = close.level.getBlockState(close.pos);
            if (!WoodBlocks.isWoodenDoor(state) || !state.getValue(BlockStateProperties.OPEN)) {
                continue;
            }
            WoodBlocks.setWoodenDoorOpen(close.level, close.pos, state, false);
            BlockPos lower = state.getValue(DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER
                    ? close.pos
                    : close.pos.below();
            close.level.playSound(
                    null,
                    lower,
                    WoodBlocks.door(state.getBlock(), false),
                    SoundSource.BLOCKS,
                    1.0F,
                    0.9F + player.getRandom().nextFloat() * 0.1F
            );
            CurseQueue.clear(player, CurseKind.DOOR_STUCK);
        }
    }

    private record Pending(ServerLevel level, BlockPos pos) {
    }
}
