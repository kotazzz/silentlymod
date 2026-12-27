package dev.silently.paper.e2e;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

/** Reflection bridge for a socket-less {@code ServerPlayer}. */
public final class NmsE2e {
    private NmsE2e() {
    }

    public static Player spawnTester(String name) {
        if (!name.matches("[A-Za-z0-9_]{1,16}")) {
            throw new IllegalArgumentException("e2e-player must be 1 to 16 letters, digits or underscores");
        }
        Player existing = Bukkit.getPlayerExact(name);
        if (existing != null) {
            return existing;
        }
        Object server = server();
        World world = overworld();
        Object level = handle(world);
        UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        Object profile = construct(cls("com.mojang.authlib.GameProfile"), new Class<?>[] {UUID.class, String.class}, uuid, name);
        Object info = call(cls("net.minecraft.server.level.ClientInformation"), "createDefault", new Class<?>[0]);
        Object bot = construct(
                cls("net.minecraft.server.level.ServerPlayer"),
                new Class<?>[] {
                        cls("net.minecraft.server.MinecraftServer"),
                        cls("net.minecraft.server.level.ServerLevel"),
                        cls("com.mojang.authlib.GameProfile"),
                        cls("net.minecraft.server.level.ClientInformation")
                },
                server,
                level,
                profile,
                info
        );
        Object flow = enumValue(cls("net.minecraft.network.protocol.PacketFlow"), "SERVERBOUND");
        Object connection = construct(cls("net.minecraft.network.Connection"), new Class<?>[] {flow.getClass()}, flow);
        Class<?> handler = cls("io.netty.channel.ChannelHandler");
        Object handlers = Array.newInstance(handler, 1);
        Array.set(handlers, 0, connection);
        construct(cls("io.netty.channel.embedded.EmbeddedChannel"), new Class<?>[] {handler.arrayType()}, handlers);
        Object cookie = call(
                cls("net.minecraft.server.network.CommonListenerCookie"),
                "createInitial",
                new Class<?>[] {cls("com.mojang.authlib.GameProfile"), boolean.class},
                profile,
                false
        );
        Object players = call(server, "getPlayerList", new Class<?>[0]);
        call(
                players,
                "placeNewPlayer",
                new Class<?>[] {
                        cls("net.minecraft.network.Connection"),
                        cls("net.minecraft.server.level.ServerPlayer"),
                        cls("net.minecraft.server.network.CommonListenerCookie")
                },
                connection,
                bot,
                cookie
        );
        Object survival = field(cls("net.minecraft.world.level.GameType"), "SURVIVAL");
        call(bot, "setGameMode", new Class<?>[] {survival.getClass()}, survival);
        E2eSession.remember(bot, connection);
        Player player = Bukkit.getPlayerExact(name);
        if (player == null) {
            throw new IllegalStateException("Headless test player did not join");
        }
        Location spawn = world.getSpawnLocation();
        int ground = world.getHighestBlockYAt(spawn.getBlockX(), spawn.getBlockZ());
        if (ground > world.getMinHeight()) {
            spawn.setY(ground + 1.0);
        }
        player.teleport(spawn);
        return player;
    }

    public static void tickTester(Object bot, Object connection) {
        if (bot == null || connection == null) {
            return;
        }
        try {
            Object listener = field(bot, "connection");
            if (listener != null) {
                try {
                    listener.getClass().getMethod("tick").invoke(listener);
                } catch (NoSuchMethodException ignored) {
                    // The packet listener has no tick on this build.
                }
                suppressKeepAlive(listener);
            }
            try {
                Object level = bot.getClass().getMethod("level").invoke(bot);
                Object chunks = level.getClass().getMethod("getChunkSource").invoke(level);
                Method move = null;
                for (Method method : chunks.getClass().getMethods()) {
                    if ("move".equals(method.getName()) && method.getParameterCount() == 1
                            && method.getParameterTypes()[0].isInstance(bot)) {
                        move = method;
                        break;
                    }
                }
                if (move != null) {
                    move.invoke(chunks, bot);
                }
            } catch (ReflectiveOperationException ignored) {
                // Chunk tracking keeps the headless player loaded.
            }
            Object channel = field(connection, "channel");
            if (channel == null) {
                return;
            }
            Method readOutbound = channel.getClass().getMethod("readOutbound");
            while (readOutbound.invoke(channel) != null) {
                // Drop outbound packets.
            }
        } catch (ReflectiveOperationException exception) {
            Bukkit.getLogger().fine("Silently test player tick: " + exception.getMessage());
        }
    }

    public static void removeTester(Object bot) {
        if (bot == null) {
            return;
        }
        try {
            Object players = call(server(), "getPlayerList", new Class<?>[0]);
            call(players, "remove", new Class<?>[] {cls("net.minecraft.server.level.ServerPlayer")}, bot);
        } catch (RuntimeException exception) {
            Bukkit.getLogger().warning("Silently could not remove the test player: " + exception.getMessage());
        }
    }

    private static void suppressKeepAlive(Object listener) {
        try {
            Object keepAlive = field(listener, "keepAlive");
            if (keepAlive == null) {
                return;
            }
            setField(keepAlive, "lastKeepAliveTx", System.nanoTime());
            Object queue = field(keepAlive, "pendingKeepAlives");
            if (queue == null) {
                return;
            }
            try {
                queue.getClass().getMethod("clear").invoke(queue);
            } catch (NoSuchMethodException exception) {
                Method poll = null;
                for (Method method : queue.getClass().getMethods()) {
                    if (method.getParameterCount() == 0 && "poll".equals(method.getName())) {
                        poll = method;
                        break;
                    }
                }
                if (poll != null) {
                    for (int i = 0; i < 32 && poll.invoke(queue) != null; i++) {
                        // Drain a bounded number so a stuck queue cannot hang the tick.
                    }
                }
            }
        } catch (ReflectiveOperationException ignored) {
            // Timeout fields moved; the player may disconnect.
        }
    }

    private static World overworld() {
        for (World world : Bukkit.getWorlds()) {
            if (world.getEnvironment() == World.Environment.NORMAL) {
                return world;
            }
        }
        if (Bukkit.getWorlds().isEmpty()) {
            throw new IllegalStateException("World is not loaded");
        }
        return Bukkit.getWorlds().getFirst();
    }

    private static Object server() {
        Object server = call(cls("net.minecraft.server.MinecraftServer"), "getServer", new Class<?>[0]);
        if (server == null) {
            throw new IllegalStateException("World is not loaded");
        }
        return server;
    }

    private static Object handle(World world) {
        return call(world, "getHandle", new Class<?>[0]);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> type, String name) {
        return Enum.valueOf((Class<? extends Enum>) type, name);
    }

    private static Class<?> cls(String name) {
        try {
            return Class.forName(name, true, Bukkit.class.getClassLoader());
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("Missing server class " + name, exception);
        }
    }

    private static Object field(Class<?> type, String name) {
        try {
            return type.getField(name).get(null);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Missing field " + type.getName() + "." + name, exception);
        }
    }

    private static Object field(Object target, String name) {
        Class<?> cursor = target.getClass();
        while (cursor != null) {
            try {
                Field field = cursor.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException exception) {
                cursor = cursor.getSuperclass();
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException(exception.getMessage(), exception);
            }
        }
        throw new IllegalStateException("Missing field " + name);
    }

    private static void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        Class<?> cursor = target.getClass();
        while (cursor != null) {
            try {
                Field field = cursor.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException exception) {
                cursor = cursor.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object construct(Class<?> type, Class<?>[] params, Object... args) {
        try {
            Constructor<?> constructor = type.getConstructor(params);
            return constructor.newInstance(args);
        } catch (InvocationTargetException exception) {
            throw wrap(exception);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not construct " + type.getSimpleName() + ": " + exception.getMessage(), exception);
        }
    }

    private static Object call(Object target, String name, Class<?>[] params, Object... args) {
        try {
            Class<?> type = target instanceof Class<?> cls ? cls : target.getClass();
            Object receiver = target instanceof Class<?> ? null : target;
            Method method = type.getMethod(name, params);
            return method.invoke(receiver, args);
        } catch (InvocationTargetException exception) {
            throw wrap(exception);
        } catch (NoSuchMethodException exception) {
            throw new IllegalStateException("Missing method "
                    + (target instanceof Class<?> cls ? cls.getSimpleName() : target.getClass().getSimpleName()) + "." + name);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception.getMessage(), exception);
        }
    }

    private static RuntimeException wrap(InvocationTargetException exception) {
        Throwable cause = exception.getCause() == null ? exception : exception.getCause();
        if (cause instanceof RuntimeException runtime) {
            return runtime;
        }
        String message = cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
        return new IllegalStateException(message, cause);
    }
}