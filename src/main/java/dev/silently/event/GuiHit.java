package dev.silently.event;

import dev.silently.config.SilentlySettings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class GuiHit {
    public static final float CHANCE = 0.25F;
    public static final int COOLDOWN_TICKS = 100;
    public static final double STRENGTH = 0.4;

    private static final Map<UUID, Long> nextHit = new HashMap<>();

    private GuiHit() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(GuiHit::onContainerOpen);
        NeoForge.EVENT_BUS.addListener(GuiHit::onServerStopping);
    }

    public static void onInventoryOpened(ServerPlayer player) {
        tryHit(player, false);
    }

    public static void force(ServerPlayer player) {
        tryHit(player, true);
    }

    private static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (event.getContainer() instanceof InventoryMenu || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        tryHit(player, false);
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        nextHit.clear();
    }

    private static void tryHit(ServerPlayer player, boolean force) {
        long now = player.serverLevel().getGameTime();
        int cooldown = Math.max(0, SilentlySettings.guiHitCooldownTicks());
        if (!force) {
            Long allowedAt = nextHit.get(player.getUUID());
            if (allowedAt != null && now < allowedAt) {
                return;
            }
            nextHit.put(player.getUUID(), now + cooldown);
            if (player.getRandom().nextFloat() >= (float) SilentlySettings.guiHitChance()) {
                return;
            }
        }
        strike(player);
        if (!force) {
            AmbientEvents.log("hit", player.getGameProfile().getName(), true, false);
        }
        nextHit.put(player.getUUID(), now + cooldown);
    }

    private static void strike(ServerPlayer player) {
        float yaw = player.getYRot() * Mth.DEG_TO_RAD;
        double x = Mth.sin(yaw);
        double z = -Mth.cos(yaw);
        player.knockback(STRENGTH, x, z);
        player.hurtMarked = true;
        player.indicateDamage(x, z);
        player.animateHurt(player.getYRot());
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.PLAYER_HURT,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );
    }
}
