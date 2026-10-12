package dev.silently.session;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TorchSwapSession implements ActiveSession {
    public static final int LOOK_TICKS = 40;
    public static final double LOOK_DISTANCE = 8.0;

    private static final Map<Place, TorchSwapSession> active = new HashMap<>();

    private final ServerLevel level;
    private final UUID playerId;
    private final BlockPos pos;
    private final BlockState original;
    private final Place place;
    private int lookTicks;
    private boolean consumed;
    private boolean finished;

    public TorchSwapSession(ServerLevel level, UUID playerId, BlockPos pos, BlockState original) {
        this.level = level;
        this.playerId = playerId;
        this.pos = pos.immutable();
        this.original = original;
        this.place = new Place(level.dimension(), this.pos);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, TorchSwapSession::onBreak);
        NeoForge.EVENT_BUS.addListener(TorchSwapSession::onDrops);
    }

    @Override
    public String eventId() {
        return "torch";
    }

    @Override
    public UUID playerId() {
        return playerId;
    }

    @Override
    public void onStart() {
        active.put(place, this);
    }

    @Override
    public void onStop() {
        active.remove(place, this);
        if (!consumed) {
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
            if (!state.is(Blocks.REDSTONE_TORCH) && !state.is(Blocks.REDSTONE_WALL_TORCH)) {
                consumed = true;
                finished = true;
                return;
            }
        }
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
        if (player == null || player.level() != level) {
            lookTicks = 0;
            return;
        }
        HitResult hit = player.pick(LOOK_DISTANCE, 1.0F, false);
        if (hit.getType() == HitResult.Type.BLOCK && ((BlockHitResult) hit).getBlockPos().equals(pos)) {
            lookTicks++;
            if (lookTicks >= LOOK_TICKS) {
                finished = true;
            }
        } else {
            lookTicks = 0;
        }
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public void appendStatus(List<Component> lines) {
        lines.add(Component.translatable(
                "commands.silently.scheduler.torch",
                playerName(),
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }

    private void restore() {
        if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
            level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        }
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.REDSTONE_TORCH) || state.is(Blocks.REDSTONE_WALL_TORCH)) {
            level.setBlock(pos, original, Block.UPDATE_ALL);
        }
    }

    private Component playerName() {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
        if (player == null) {
            return Component.translatable("commands.silently.scheduler.offline", playerId.toString());
        }
        return player.getDisplayName();
    }

    private static void onBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        TorchSwapSession session = active.get(new Place(level.dimension(), event.getPos()));
        if (session == null) {
            return;
        }
        session.consumed = true;
        session.finished = true;
    }

    private static void onDrops(BlockDropsEvent event) {
        TorchSwapSession session = active.get(new Place(event.getLevel().dimension(), event.getPos()));
        if (session == null) {
            return;
        }
        event.getDrops().clear();
        event.setDroppedExperience(0);
        BlockPos pos = event.getPos();
        event.getDrops().add(new ItemEntity(
                event.getLevel(),
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                new ItemStack(Items.TORCH)
        ));
    }

    private record Place(ResourceKey<Level> dimension, BlockPos pos) {
    }
}
