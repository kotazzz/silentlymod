package dev.silently.paper.util;

import org.bukkit.entity.Player;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class TabListReflection {
    private static volatile State state = State.UNPROBED;

    private static Method getHandle;
    private static Field connectionField;
    private static Method sendPacket;
    private static Constructor<?> addConstructor;
    private static Constructor<?> removeConstructor;
    private static Constructor<?> profileConstructor;
    private static Constructor<?> entryConstructor;
    private static Object addPlayerAction;
    private static Object updateListedAction;
    private static Object updateLatencyAction;
    private static Object updateDisplayNameAction;
    private static Object survivalGameType;
    private static boolean singleEntryCtor;

    private enum State {
        UNPROBED,
        READY,
        FAILED
    }

    private TabListReflection() {
    }

    public static boolean sendFakeEntry(Player viewer, UUID fakeId, String name, Logger logger) {
        if (!ensure(viewer, logger)) {
            return false;
        }
        try {
            EnumSet actions = EnumSet.of(
                    (Enum) addPlayerAction,
                    (Enum) updateListedAction,
                    (Enum) updateLatencyAction,
                    (Enum) updateDisplayNameAction
            );
            Object entry = buildEntry(fakeId, name);
            Object packet = singleEntryCtor
                    ? addConstructor.newInstance(actions, entry)
                    : addConstructor.newInstance(actions, List.of(entry));
            send(viewer, packet);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            logger.log(Level.WARNING, "Silently double_tab add failed", exception);
            return false;
        }
    }

    public static boolean sendLatency(Player viewer, UUID targetId, int latency, Logger logger) {
        if (!ensure(viewer, logger)) {
            return false;
        }
        try {
            EnumSet actions = EnumSet.of((Enum) updateLatencyAction);
            Object entry = buildLatencyEntry(targetId, latency);
            Object packet = singleEntryCtor
                    ? addConstructor.newInstance(actions, entry)
                    : addConstructor.newInstance(actions, List.of(entry));
            send(viewer, packet);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            logger.log(Level.WARNING, "Silently tab latency packet failed", exception);
            return false;
        }
    }

    public static boolean removeEntry(Player viewer, UUID fakeId, Logger logger) {
        if (!ensure(viewer, logger)) {
            return false;
        }
        try {
            Object packet = removeConstructor.newInstance(List.of(fakeId));
            send(viewer, packet);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            logger.log(Level.WARNING, "Silently double_tab remove failed", exception);
            return false;
        }
    }

    private static Object buildEntry(UUID id, String name) throws ReflectiveOperationException {
        return buildEntry(id, name, 0);
    }

    private static Object buildLatencyEntry(UUID id, int latency) throws ReflectiveOperationException {
        return buildEntry(id, "x", latency);
    }

    private static Object buildEntry(UUID id, String name, int latency) throws ReflectiveOperationException {
        Object profile = profileConstructor.newInstance(id, name);
        Class<?>[] types = entryConstructor.getParameterTypes();
        Object[] args = new Object[types.length];
        boolean latencySet = false;
        for (int index = 0; index < types.length; index++) {
            Class<?> type = types[index];
            if (type == UUID.class) {
                args[index] = id;
            } else if (type.getName().equals("com.mojang.authlib.GameProfile")) {
                args[index] = profile;
            } else if (type == boolean.class || type == Boolean.class) {
                args[index] = true;
            } else if (type == int.class || type == Integer.class) {
                args[index] = latencySet ? 0 : latency;
                latencySet = true;
            } else if (type.getName().equals("net.minecraft.world.level.GameType")) {
                args[index] = survivalGameType;
            } else {
                args[index] = null;
            }
        }
        return entryConstructor.newInstance(args);
    }

    private static void send(Player viewer, Object packet) throws ReflectiveOperationException {
        Object handle = getHandle.invoke(viewer);
        Object connection = connectionField.get(handle);
        sendPacket.invoke(connection, packet);
    }

    private static boolean ensure(Player viewer, Logger logger) {
        if (state == State.READY) {
            return true;
        }
        if (state == State.FAILED) {
            return false;
        }
        synchronized (TabListReflection.class) {
            if (state != State.UNPROBED) {
                return state == State.READY;
            }
            try {
                Class<?> craftPlayer = Class.forName("org.bukkit.craftbukkit.entity.CraftPlayer");
                getHandle = craftPlayer.getMethod("getHandle");
                Object handle = getHandle.invoke(viewer);
                connectionField = handle.getClass().getField("connection");
                Object connection = connectionField.get(handle);

                profileConstructor = Class.forName("com.mojang.authlib.GameProfile")
                        .getConstructor(UUID.class, String.class);

                Class<?> addPacketClass = Class.forName(
                        "net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket");
                Class<?> removePacketClass = Class.forName(
                        "net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket");
                Class<?> actionClass = Class.forName(
                        "net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket$Action");
                Class<?> entryClass = Class.forName(
                        "net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket$Entry");
                Class<?> gameTypeClass = Class.forName("net.minecraft.world.level.GameType");

                addPlayerAction = Enum.valueOf((Class) actionClass, "ADD_PLAYER");
                updateListedAction = Enum.valueOf((Class) actionClass, "UPDATE_LISTED");
                updateLatencyAction = Enum.valueOf((Class) actionClass, "UPDATE_LATENCY");
                updateDisplayNameAction = Enum.valueOf((Class) actionClass, "UPDATE_DISPLAY_NAME");
                survivalGameType = Enum.valueOf((Class) gameTypeClass, "SURVIVAL");

                for (Constructor<?> constructor : entryClass.getDeclaredConstructors()) {
                    if (constructor.getParameterCount() >= 5) {
                        entryConstructor = constructor;
                        entryConstructor.setAccessible(true);
                        break;
                    }
                }
                if (entryConstructor == null) {
                    throw new IllegalStateException("Entry constructor missing");
                }

                for (Constructor<?> constructor : addPacketClass.getConstructors()) {
                    Class<?>[] types = constructor.getParameterTypes();
                    if (types.length == 2
                            && EnumSet.class.isAssignableFrom(types[0])
                            && entryClass.isAssignableFrom(types[1])) {
                        addConstructor = constructor;
                        singleEntryCtor = true;
                        break;
                    }
                }
                if (addConstructor == null) {
                    for (Constructor<?> constructor : addPacketClass.getConstructors()) {
                        Class<?>[] types = constructor.getParameterTypes();
                        if (types.length == 2
                                && EnumSet.class.isAssignableFrom(types[0])
                                && List.class.isAssignableFrom(types[1])) {
                            addConstructor = constructor;
                            singleEntryCtor = false;
                            break;
                        }
                    }
                }
                if (addConstructor == null) {
                    throw new IllegalStateException("Player info update constructor missing");
                }
                addConstructor.setAccessible(true);

                removeConstructor = removePacketClass.getConstructor(List.class);
                removeConstructor.setAccessible(true);

                Class<?> packetClass = Class.forName("net.minecraft.network.protocol.Packet");
                sendPacket = connection.getClass().getMethod("send", packetClass);

                state = State.READY;
                return true;
            } catch (ReflectiveOperationException | ClassCastException | IllegalArgumentException exception) {
                state = State.FAILED;
                if (logger != null) {
                    logger.log(Level.WARNING, "Silently double_tab reflection unavailable", exception);
                }
                return false;
            }
        }
    }
}
