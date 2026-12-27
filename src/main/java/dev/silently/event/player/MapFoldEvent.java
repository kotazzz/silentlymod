package dev.silently.event.player;

import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class MapFoldEvent implements AmbientEvent {
    public static final String ID = "map_fold";
    private static final Map<UUID, Noise> active = new HashMap<>();

    static {
        NeoForge.EVENT_BUS.addListener(MapFoldEvent::onTick);
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 4;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        CurseQueue.arm(player, CurseKind.MAP_FOLD);
        return TriggerResult.ok(Component.translatable("commands.silently.event.map_fold.success"));
    }

    private static void onTick(ServerTickEvent.Post event) {
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (CurseQueue.has(player, CurseKind.MAP_FOLD) && !active.containsKey(player.getUUID())) {
                tryStart(player);
            }
        }
        Iterator<Map.Entry<UUID, Noise>> iterator = active.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Noise> entry = iterator.next();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            Noise noise = entry.getValue();
            noise.ticks--;
            if (player == null) {
                iterator.remove();
                continue;
            }
            if (noise.ticks > 0) {
                continue;
            }
            restore(player, noise.mapId);
            CurseQueue.clear(player, CurseKind.MAP_FOLD);
            iterator.remove();
        }
    }

    private static void tryStart(ServerPlayer player) {
        ItemStack map = heldMap(player);
        if (map == null) {
            return;
        }
        MapId id = map.get(DataComponents.MAP_ID);
        if (id == null) {
            return;
        }
        MapItemSavedData data = player.serverLevel().getMapData(id);
        if (data == null) {
            return;
        }
        sendNoise(player, id, data);
        active.put(player.getUUID(), new Noise(id, 20));
    }

    private static void restore(ServerPlayer player, MapId mapId) {
        MapItemSavedData data = player.serverLevel().getMapData(mapId);
        if (data == null) {
            return;
        }
        var packet = data.getUpdatePacket(mapId, player);
        if (packet != null) {
            player.connection.send(packet);
        }
    }

    private static void sendNoise(ServerPlayer player, MapId id, MapItemSavedData data) {
        byte[] colors = new byte[MapItem.IMAGE_WIDTH * MapItem.IMAGE_HEIGHT];
        for (int i = 0; i < colors.length; i++) {
            colors[i] = (byte) player.getRandom().nextInt(64);
        }
        player.connection.send(new ClientboundMapItemDataPacket(
                id,
                data.scale,
                data.locked,
                Optional.empty(),
                Optional.of(new MapItemSavedData.MapPatch(0, 0, MapItem.IMAGE_WIDTH, MapItem.IMAGE_HEIGHT, colors))
        ));
    }

    private static ItemStack heldMap(ServerPlayer player) {
        ItemStack main = player.getMainHandItem();
        if (main.is(Items.FILLED_MAP)) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (off.is(Items.FILLED_MAP)) {
            return off;
        }
        return null;
    }

    private static final class Noise {
        private final MapId mapId;
        private int ticks;

        private Noise(MapId mapId, int ticks) {
            this.mapId = mapId;
            this.ticks = ticks;
        }
    }
}
