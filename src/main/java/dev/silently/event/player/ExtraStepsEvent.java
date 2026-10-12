package dev.silently.event.player;

import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ExtraStepsEvent implements AmbientEvent {
    public static final String ID = "steps";
    public static final int WALK_TICKS = 100;
    public static final int ECHO_TICKS = 40;
    private static final Map<UUID, Walk> walks = new HashMap<>();

    static {
        NeoForge.EVENT_BUS.addListener(ExtraStepsEvent::onTick);
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        CurseQueue.arm(player, CurseKind.STEPS);
        walks.put(player.getUUID(), new Walk());
        return TriggerResult.ok(Component.translatable("commands.silently.event.steps.success"));
    }

    private static void onTick(ServerTickEvent.Post event) {
        if (walks.isEmpty()) {
            return;
        }
        walks.entrySet().removeIf(entry -> {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                return false;
            }
            if (!CurseQueue.has(player, CurseKind.STEPS)) {
                return true;
            }
            return advance(player, entry.getValue());
        });
    }

    private static boolean advance(ServerPlayer player, Walk walk) {
        if (walk.echo > 0) {
            walk.echo--;
            if (walk.echo % 8 == 0 && walk.sound != null) {
                player.serverLevel().playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        walk.sound,
                        SoundSource.PLAYERS,
                        0.15F,
                        1.0F
                );
            }
            if (walk.echo <= 0) {
                CurseQueue.clear(player, CurseKind.STEPS);
                return true;
            }
            return false;
        }
        Vec3 motion = player.getDeltaMovement();
        Vec3 look = player.getLookAngle();
        double horiz = motion.x * motion.x + motion.z * motion.z;
        double forward = motion.x * look.x + motion.z * look.z;
        if (horiz > 0.008 && forward > 0.05 && player.onGround()) {
            walk.ticks++;
            walk.pause = 0;
            if (walk.ticks >= WALK_TICKS) {
                walk.ready = true;
            }
            return false;
        }
        if (walk.ready && horiz < 0.002) {
            BlockPos below = player.blockPosition().below();
            walk.sound = player.serverLevel().getBlockState(below).getSoundType(player.serverLevel(), below, player).getStepSound();
            walk.echo = ECHO_TICKS;
            return false;
        }
        walk.pause++;
        if (!walk.ready && walk.pause > 10) {
            walk.ticks = 0;
        }
        return false;
    }

    private static final class Walk {
        private int ticks;
        private int pause;
        private int echo;
        private boolean ready;
        private SoundEvent sound;
    }
}
