package dev.silently.session;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FurnaceLitSession implements ActiveSession {
    private static final Map<Place, FurnaceLitSession> active = new HashMap<>();

    private final ServerLevel level;
    private final UUID playerId;
    private final BlockPos pos;
    private final Place place;
    private boolean finished;

    public FurnaceLitSession(ServerLevel level, UUID playerId, BlockPos pos) {
        this.level = level;
        this.playerId = playerId;
        this.pos = pos.immutable();
        this.place = new Place(level.dimension(), this.pos);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(FurnaceLitSession::onFurnaceClosed);
    }

    public static boolean isTracked(ServerLevel level, BlockPos pos) {
        return active.containsKey(new Place(level.dimension(), pos));
    }

    @Override
    public String eventId() {
        return "furnace";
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
    }

    @Override
    public void tick() {
        if (finished || level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof AbstractFurnaceBlockEntity)) {
            finished = true;
        }
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public void appendStatus(List<Component> lines) {
        lines.add(Component.translatable(
                "commands.silently.scheduler.furnace",
                playerName(),
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }

    private void extinguish() {
        if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof AbstractFurnaceBlock)) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        boolean burning = false;
        if (blockEntity instanceof AbstractFurnaceBlockEntity furnace) {
            burning = furnace.saveCustomOnly(level.registryAccess()).getInt("BurnTime") > 0;
        }
        level.setBlock(pos, state.setValue(AbstractFurnaceBlock.LIT, burning), Block.UPDATE_ALL);
    }

    private Component playerName() {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
        if (player == null) {
            return Component.translatable("commands.silently.scheduler.offline", playerId.toString());
        }
        return player.getDisplayName();
    }

    private static void onFurnaceClosed(PlayerContainerEvent.Close event) {
        if (!(event.getContainer() instanceof AbstractFurnaceMenu menu) || menu.slots.isEmpty()) {
            return;
        }
        if (!(menu.getSlot(0).container instanceof AbstractFurnaceBlockEntity furnace)) {
            return;
        }
        if (furnace.getLevel() == null) {
            return;
        }
        FurnaceLitSession session = active.get(new Place(furnace.getLevel().dimension(), furnace.getBlockPos()));
        if (session == null) {
            return;
        }
        session.extinguish();
        session.finished = true;
    }

    private record Place(ResourceKey<Level> dimension, BlockPos pos) {
    }
}
