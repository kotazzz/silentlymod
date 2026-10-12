package dev.silently.client;

import dev.silently.item.RenamedItems;
import dev.silently.network.ClientHooks;
import dev.silently.network.HoverPayload;
import dev.silently.network.InventoryOpenPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public final class SilentlyClient {
    private static String forcedTitle;
    private static boolean hovering;
    private static int hoverContainer = -1;
    private static int hoverSlot = -1;

    private SilentlyClient() {
    }

    public static void register() {
        ClientHooks.setTitleHandler(SilentlyClient::applyTitle);
        ClientHooks.setCueHandler(ClientCues::handle);
        NeoForge.EVENT_BUS.addListener(SilentlyClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(SilentlyClient::onScreenOpening);
        NeoForge.EVENT_BUS.addListener(ClientCues::onChat);
        NeoForge.EVENT_BUS.addListener(ClientCues::onScreenOpening);
        NeoForge.EVENT_BUS.addListener(SilentlyClient::onLogout);
    }

    private static void applyTitle(String title) {
        forcedTitle = title;
        pushTitle();
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        pushTitle();
        watchHover();
        ClientCues.tick();
    }

    private static void onScreenOpening(ScreenEvent.Opening event) {
        Screen screen = event.getNewScreen();
        if (Minecraft.getInstance().player == null) {
            return;
        }
        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
            PacketDistributor.sendToServer(new InventoryOpenPayload());
        }
    }

    private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        forcedTitle = null;
        clearHover();
        ClientCues.clear();
        Minecraft.getInstance().updateTitle();
    }

    private static void pushTitle() {
        if (forcedTitle != null) {
            Minecraft.getInstance().getWindow().setTitle(forcedTitle);
        }
    }

    private static void watchHover() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !(minecraft.screen instanceof AbstractContainerScreen<?> screen)) {
            clearHover();
            return;
        }
        Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !RenamedItems.isMarked(slot.getItem())) {
            clearHover();
            return;
        }
        int containerId = screen.getMenu().containerId;
        int slotIndex = slot.index;
        if (hovering && hoverContainer == containerId && hoverSlot == slotIndex) {
            return;
        }
        hovering = true;
        hoverContainer = containerId;
        hoverSlot = slotIndex;
        PacketDistributor.sendToServer(new HoverPayload(true, containerId, slotIndex));
    }

    private static void clearHover() {
        if (!hovering) {
            return;
        }
        hovering = false;
        hoverContainer = -1;
        hoverSlot = -1;
        if (Minecraft.getInstance().player != null) {
            PacketDistributor.sendToServer(new HoverPayload(false, -1, -1));
        }
    }
}
