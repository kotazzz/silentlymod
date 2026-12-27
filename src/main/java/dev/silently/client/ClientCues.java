package dev.silently.client;

import dev.silently.mixin.ClientPacketListenerAccess;
import dev.silently.mixin.ScreenAccess;
import dev.silently.network.ChatRedirectPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.ChestMenu;
import net.neoforged.neoforge.client.event.ClientChatEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.mojang.authlib.GameProfile;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ClientCues {
    private static boolean swallow;
    private static boolean fakeCommand;
    private static boolean hideContainerTitle;
    private static boolean skyHidden;
    private static int overlayTicks;
    private static float nudgeYaw;
    private static float nudgePitch;
    private static int nudgeTicks;
    private static UUID tabId;
    private static int tabTicks;
    private static UUID pingTarget;
    private static int pingTicks;
    private static int pingSaved;
    private static int badPingTicks;
    private static final Map<UUID, Integer> badPingSaved = new HashMap<>();

    private ClientCues() {
    }

    public static boolean skyHidden() {
        return skyHidden;
    }

    public static void handle(String cue, String data) {
        switch (cue) {
            case "look" -> startNudge(data);
            case "sky" -> skyHidden = "1".equals(data);
            case "chat" -> {
                swallow = "swallow".equals(data);
                fakeCommand = "command".equals(data);
            }
            case "tab" -> showTab();
            case "tab_ping" -> startTabPing(parseTicks(data));
            case "bad_ping" -> startBadPing(parseTicks(data));
            case "container" -> hideContainerTitle = true;
            case "overlay" -> overlayTicks = parseTicks(data);
            default -> {
            }
        }
    }

    public static void tick() {
        tickNudge();
        tickOverlay();
        tickTab();
        tickTabPing();
        tickBadPing();
    }

    public static void onChat(ClientChatEvent event) {
        if (swallow) {
            swallow = false;
            event.setCanceled(true);
            return;
        }
        if (!fakeCommand) {
            return;
        }
        fakeCommand = false;
        event.setCanceled(true);
        rewriteHistory(event.getMessage());
        PacketDistributor.sendToServer(new ChatRedirectPayload(event.getMessage()));
    }

    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (!hideContainerTitle) {
            return;
        }
        Screen screen = event.getNewScreen();
        if (!(screen instanceof AbstractContainerScreen<?> container) || !(container.getMenu() instanceof ChestMenu)) {
            return;
        }
        ((ScreenAccess) screen).silently$setTitle(Component.empty());
        hideContainerTitle = false;
    }

    public static void clear() {
        swallow = false;
        fakeCommand = false;
        hideContainerTitle = false;
        skyHidden = false;
        overlayTicks = 0;
        nudgeTicks = 0;
        removeTab();
        restoreTabPing();
        restoreBadPing();
    }

    private static void startNudge(String data) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        revertNudge();
        String[] parts = data.split(",");
        if (parts.length != 2) {
            return;
        }
        try {
            nudgeYaw = Float.parseFloat(parts[0]);
            nudgePitch = Float.parseFloat(parts[1]);
        } catch (NumberFormatException exception) {
            return;
        }
        minecraft.player.setYRot(minecraft.player.getYRot() + nudgeYaw);
        minecraft.player.setXRot(Mth.clamp(minecraft.player.getXRot() + nudgePitch, -90.0F, 90.0F));
        nudgeTicks = 1;
    }

    private static void tickNudge() {
        if (nudgeTicks <= 0) {
            return;
        }
        nudgeTicks--;
        if (nudgeTicks == 0) {
            revertNudge();
        }
    }

    private static void revertNudge() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || (nudgeYaw == 0.0F && nudgePitch == 0.0F)) {
            nudgeYaw = 0.0F;
            nudgePitch = 0.0F;
            return;
        }
        minecraft.player.setYRot(minecraft.player.getYRot() - nudgeYaw);
        minecraft.player.setXRot(Mth.clamp(minecraft.player.getXRot() - nudgePitch, -90.0F, 90.0F));
        nudgeYaw = 0.0F;
        nudgePitch = 0.0F;
    }

    private static void tickOverlay() {
        if (overlayTicks <= 0) {
            return;
        }
        overlayTicks--;
        if (overlayTicks == 0) {
            Minecraft.getInstance().gui.setOverlayMessage(Component.empty(), false);
        }
    }

    private static void showTab() {
        removeTab();
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        if (connection == null || minecraft.player == null) {
            return;
        }
        GameProfile own = minecraft.player.getGameProfile();
        tabId = UUID.randomUUID();
        GameProfile fake = new GameProfile(tabId, own.getName());
        fake.getProperties().putAll(own.getProperties());
        PlayerInfo info = new PlayerInfo(fake, false);
        ClientPacketListenerAccess access = (ClientPacketListenerAccess) connection;
        access.silently$playerInfoMap().put(tabId, info);
        access.silently$listedPlayers().add(info);
        tabTicks = 20;
    }

    private static void tickTab() {
        if (tabTicks <= 0) {
            return;
        }
        tabTicks--;
        if (tabTicks == 0) {
            removeTab();
        }
    }

    private static void removeTab() {
        if (tabId == null) {
            return;
        }
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            ClientPacketListenerAccess access = (ClientPacketListenerAccess) connection;
            PlayerInfo info = access.silently$playerInfoMap().remove(tabId);
            if (info != null) {
                access.silently$listedPlayers().remove(info);
            }
        }
        tabId = null;
        tabTicks = 0;
    }

    private static void rewriteHistory(String message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui == null) {
            return;
        }
        var recent = minecraft.gui.getChat().getRecentChat();
        if (!recent.isEmpty() && message.equals(recent.peekLast())) {
            recent.removeLast();
        }
        minecraft.gui.getChat().addRecentChat("/" + message);
    }

    private static void startTabPing(int ticks) {
        restoreTabPing();
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        if (connection == null || minecraft.player == null) {
            return;
        }
        var infos = connection.getOnlinePlayers().stream().toList();
        if (infos.isEmpty()) {
            return;
        }
        PlayerInfo info = infos.get(minecraft.player.getRandom().nextInt(infos.size()));
        pingTarget = info.getProfile().getId();
        pingSaved = info.getLatency();
        pingTicks = Math.max(1, ticks);
        setLatency(info, -1);
    }

    private static void tickTabPing() {
        if (pingTicks <= 0) {
            return;
        }
        pingTicks--;
        applyLatency(pingTarget, -1);
        if (pingTicks == 0) {
            restoreTabPing();
        }
    }

    private static void restoreTabPing() {
        if (pingTarget != null) {
            applyLatency(pingTarget, pingSaved);
        }
        pingTarget = null;
        pingTicks = 0;
        pingSaved = 0;
    }

    private static void startBadPing(int ticks) {
        restoreBadPing();
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        if (connection == null) {
            return;
        }
        for (PlayerInfo info : connection.getOnlinePlayers()) {
            badPingSaved.put(info.getProfile().getId(), info.getLatency());
            setLatency(info, 1000);
        }
        badPingTicks = Math.max(1, ticks);
    }

    private static void tickBadPing() {
        if (badPingTicks <= 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        if (connection != null) {
            for (PlayerInfo info : connection.getOnlinePlayers()) {
                setLatency(info, 1000);
            }
        }
        badPingTicks--;
        if (badPingTicks == 0) {
            restoreBadPing();
        }
    }

    private static void restoreBadPing() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        if (connection != null) {
            for (Map.Entry<UUID, Integer> entry : badPingSaved.entrySet()) {
                PlayerInfo info = connection.getPlayerInfo(entry.getKey());
                if (info != null) {
                    setLatency(info, entry.getValue());
                }
            }
        }
        badPingSaved.clear();
        badPingTicks = 0;
    }

    private static void applyLatency(UUID id, int latency) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        if (connection == null || id == null) {
            return;
        }
        PlayerInfo info = connection.getPlayerInfo(id);
        if (info != null) {
            setLatency(info, latency);
        }
    }

    private static void setLatency(PlayerInfo info, int latency) {
        try {
            var method = PlayerInfo.class.getDeclaredMethod("setLatency", int.class);
            method.setAccessible(true);
            method.invoke(info, latency);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    private static int parseTicks(String data) {
        try {
            return Integer.parseInt(data);
        } catch (NumberFormatException exception) {
            return 45;
        }
    }
}
