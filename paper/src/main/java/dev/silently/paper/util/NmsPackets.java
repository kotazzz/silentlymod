package dev.silently.paper.util;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class NmsPackets {
    private static volatile boolean probed;
    private static volatile boolean ready;
    private static Method getHandle;
    private static Field connectionField;
    private static Method sendPacket;
    private static Method asNmsCopy;
    private static Constructor<?> slotConstructor;
    private static Object emptyNms;
    private static Method copyWithCount;
    private static Constructor<?> mapIdConstructor;
    private static Constructor<?> mapPatchConstructor;
    private static Constructor<?> mapPacketConstructor;
    private static Method craftMapGetId;
    private static Object emptyDecorations;
    private static Object emptyPatch;

    private NmsPackets() {
    }

    public static boolean available(Player player, Logger logger) {
        return ensure(player, logger);
    }

    public static boolean sendSlot(Player viewer, int slot, ItemStack bukkit, int fakeCount, Logger logger) {
        if (!ensure(viewer, logger)) {
            return false;
        }
        try {
            Object nms;
            if (bukkit == null || bukkit.getType().isAir() || fakeCount == 0) {
                nms = emptyNms;
            } else {
                nms = asNmsCopy.invoke(null, bukkit);
                if (fakeCount > 0) {
                    nms = copyWithCount.invoke(nms, fakeCount);
                }
            }
            Object packet = slotConstructor.newInstance(-2, 0, slot, nms);
            send(viewer, packet);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            if (logger != null) {
                logger.log(Level.WARNING, "Silently fake slot packet failed", exception);
            }
            return false;
        }
    }

    public static boolean sendMapNoise(Player viewer, int mapId, byte scale, boolean locked, Logger logger) {
        if (!ensure(viewer, logger) || mapPacketConstructor == null) {
            return false;
        }
        try {
            byte[] colors = new byte[128 * 128];
            for (int i = 0; i < colors.length; i++) {
                colors[i] = (byte) (i * 13);
            }
            Object id = mapIdConstructor.newInstance(mapId);
            Object patch = mapPatchConstructor.newInstance(0, 0, 128, 128, colors);
            Object packet = mapPacketConstructor.newInstance(
                    id,
                    scale,
                    locked,
                    emptyDecorations,
                    Optional.of(patch)
            );
            send(viewer, packet);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            if (logger != null) {
                logger.log(Level.WARNING, "Silently map noise packet failed", exception);
            }
            return false;
        }
    }

    private static void send(Player viewer, Object packet) throws ReflectiveOperationException {
        Object handle = getHandle.invoke(viewer);
        Object connection = connectionField.get(handle);
        sendPacket.invoke(connection, packet);
    }

    private static boolean ensure(Player viewer, Logger logger) {
        if (probed) {
            return ready;
        }
        synchronized (NmsPackets.class) {
            if (probed) {
                return ready;
            }
            try {
                Class<?> craftPlayer = Class.forName("org.bukkit.craftbukkit.entity.CraftPlayer");
                getHandle = craftPlayer.getMethod("getHandle");
                Object handle = getHandle.invoke(viewer);
                connectionField = handle.getClass().getField("connection");
                Object connection = connectionField.get(handle);
                Class<?> packetClass = Class.forName("net.minecraft.network.protocol.Packet");
                sendPacket = connection.getClass().getMethod("send", packetClass);

                Class<?> craftItem = Class.forName("org.bukkit.craftbukkit.inventory.CraftItemStack");
                asNmsCopy = craftItem.getMethod("asNMSCopy", ItemStack.class);
                Class<?> nmsStack = Class.forName("net.minecraft.world.item.ItemStack");
                emptyNms = nmsStack.getField("EMPTY").get(null);
                copyWithCount = nmsStack.getMethod("copyWithCount", int.class);
                slotConstructor = Class.forName("net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket")
                        .getConstructor(int.class, int.class, int.class, nmsStack);

                try {
                    Class<?> mapIdClass = Class.forName("net.minecraft.world.level.saveddata.maps.MapId");
                    Class<?> patchClass = Class.forName("net.minecraft.world.level.saveddata.maps.MapItemSavedData$MapPatch");
                    Class<?> mapPacketClass = Class.forName("net.minecraft.network.protocol.game.ClientboundMapItemDataPacket");
                    mapIdConstructor = mapIdClass.getConstructor(int.class);
                    mapPatchConstructor = patchClass.getConstructor(int.class, int.class, int.class, int.class, byte[].class);
                    mapPacketConstructor = mapPacketClass.getConstructor(
                            mapIdClass,
                            byte.class,
                            boolean.class,
                            Optional.class,
                            Optional.class
                    );
                    emptyDecorations = Optional.empty();
                    emptyPatch = Optional.empty();
                } catch (ReflectiveOperationException ignored) {
                    mapPacketConstructor = null;
                }

                ready = true;
            } catch (ReflectiveOperationException | RuntimeException exception) {
                ready = false;
                if (logger != null) {
                    logger.log(Level.WARNING, "Silently NMS packets unavailable", exception);
                }
            }
            probed = true;
            return ready;
        }
    }
}
