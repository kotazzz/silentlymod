package dev.silently.session;

import dev.silently.event.world.PhantomRecordEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PhantomRecordSession implements ActiveSession {
    private static final Map<Place, PhantomRecordSession> active = new HashMap<>();

    private final ServerLevel level;
    private final UUID playerId;
    private final BlockPos pos;
    private final Place place;
    private boolean finished;

    public PhantomRecordSession(ServerLevel level, UUID playerId, BlockPos pos) {
        this.level = level;
        this.playerId = playerId;
        this.pos = pos.immutable();
        this.place = new Place(level.dimension(), this.pos);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(PhantomRecordSession::onRightClick);
        NeoForge.EVENT_BUS.addListener(PhantomRecordSession::onBlockBreak);
    }

    public static boolean isTracked(ServerLevel level, BlockPos pos) {
        return active.containsKey(new Place(level.dimension(), pos));
    }

    @Override
    public String eventId() {
        return PhantomRecordEvent.ID;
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
        silence();
    }

    @Override
    public void tick() {
        if (finished || level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof JukeboxBlockEntity jukebox)
                || !jukebox.getTheItem().is(Items.MUSIC_DISC_13)
                || !jukebox.getSongPlayer().isPlaying()) {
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
                "commands.silently.scheduler.phantom_record",
                playerName(),
                pos.getX(),
                pos.getY(),
                pos.getZ()
        ));
    }

    private void silence() {
        if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof JukeboxBlockEntity jukebox
                && jukebox.getTheItem().is(Items.MUSIC_DISC_13)) {
            jukebox.setTheItem(ItemStack.EMPTY);
        }
    }

    private Component playerName() {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
        if (player == null) {
            return Component.translatable("commands.silently.scheduler.offline", playerId.toString());
        }
        return player.getDisplayName();
    }

    private static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        PhantomRecordSession session = active.get(new Place(level.dimension(), event.getPos()));
        if (session == null || session.finished) {
            return;
        }
        if (event.getEntity().isSecondaryUseActive() && !event.getItemStack().isEmpty()) {
            return;
        }
        session.silence();
        session.finished = true;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        PhantomRecordSession session = active.get(new Place(level.dimension(), event.getPos()));
        if (session == null) {
            return;
        }
        session.silence();
        session.finished = true;
    }

    private record Place(ResourceKey<Level> dimension, BlockPos pos) {
    }
}
