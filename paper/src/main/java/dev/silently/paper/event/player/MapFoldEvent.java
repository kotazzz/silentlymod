package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.curse.CurseKind;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.EventParity;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.util.NmsPackets;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapView;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

public final class MapFoldEvent implements AmbientEvent {
    public static final String ID = "map_fold";
    private static final Map<UUID, Noise> active = new HashMap<>();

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
    public EventParity parity() {
        return EventParity.DEGRADED;
    }

    @Override
    public TriggerResult trigger(Player player) {
        CurseQueue.arm(player, CurseKind.MAP_FOLD);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.map_fold.success"));
    }

    public static void tickAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (CurseQueue.has(player, CurseKind.MAP_FOLD) && !active.containsKey(player.getUniqueId())) {
                tryStart(player);
            }
        }
        Iterator<Map.Entry<UUID, Noise>> iterator = active.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Noise> entry = iterator.next();
            Player player = Bukkit.getPlayer(entry.getKey());
            Noise noise = entry.getValue();
            noise.ticks--;
            if (player == null) {
                iterator.remove();
                continue;
            }
            if (noise.ticks > 0) {
                continue;
            }
            restore(player, noise.view);
            CurseQueue.clear(player, CurseKind.MAP_FOLD);
            iterator.remove();
        }
    }

    public static void clear() {
        active.clear();
    }

    private static void tryStart(Player player) {
        MapView view = heldMap(player);
        if (view == null) {
            return;
        }
        Logger logger = SilentlyPaperPlugin.get() == null ? Bukkit.getLogger() : SilentlyPaperPlugin.get().getLogger();
        byte scale = view.getScale().getValue();
        if (!NmsPackets.sendMapNoise(player, view.getId(), scale, view.isLocked(), logger)) {
            return;
        }
        active.put(player.getUniqueId(), new Noise(view, 20));
    }

    private static void restore(Player player, MapView view) {
        if (view != null) {
            player.sendMap(view);
        }
    }

    private static MapView heldMap(Player player) {
        MapView main = mapView(player.getInventory().getItemInMainHand());
        if (main != null) {
            return main;
        }
        return mapView(player.getInventory().getItemInOffHand());
    }

    private static MapView mapView(ItemStack stack) {
        if (stack == null || stack.getType() != Material.FILLED_MAP) {
            return null;
        }
        if (!(stack.getItemMeta() instanceof MapMeta meta) || !meta.hasMapView()) {
            return null;
        }
        return meta.getMapView();
    }

    private static final class Noise {
        private final MapView view;
        private int ticks;

        private Noise(MapView view, int ticks) {
            this.view = view;
            this.ticks = ticks;
        }
    }
}
