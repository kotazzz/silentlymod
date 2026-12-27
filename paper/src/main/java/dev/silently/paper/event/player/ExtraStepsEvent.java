package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;

import dev.silently.paper.curse.CurseKind;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class ExtraStepsEvent implements AmbientEvent {
    public static final String ID = "steps";
    public static final int WALK_TICKS = 100;
    public static final int ECHO_TICKS = 40;
    private static final Map<UUID, Walk> walks = new HashMap<>();

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 8;
    }

    @Override
    public TriggerResult trigger(Player player) {
        CurseQueue.arm(player, CurseKind.STEPS);
        walks.put(player.getUniqueId(), new Walk());
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.steps.success"));
    }

    @SuppressWarnings("unused")
    public static void tickAll(JavaPlugin plugin) {
        if (walks.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Walk>> iterator = walks.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Walk> entry = iterator.next();
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null) {
                continue;
            }
            if (!CurseQueue.has(player, CurseKind.STEPS)) {
                iterator.remove();
                continue;
            }
            if (advance(player, entry.getValue())) {
                iterator.remove();
            }
        }
    }

    private static boolean advance(Player player, Walk walk) {
        if (walk.echo > 0) {
            walk.echo--;
            if (walk.echo % 8 == 0 && walk.sound != null) {
                player.getWorld().playSound(
                        player.getLocation(),
                        walk.sound,
                        SoundCategory.PLAYERS,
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
        Vector motion = player.getVelocity();
        Vector look = player.getLocation().getDirection();
        double horiz = motion.getX() * motion.getX() + motion.getZ() * motion.getZ();
        double forward = motion.getX() * look.getX() + motion.getZ() * look.getZ();
        if (horiz > 0.008 && forward > 0.05 && player.isOnGround()) {
            walk.ticks++;
            walk.pause = 0;
            if (walk.ticks >= WALK_TICKS) {
                walk.ready = true;
            }
            return false;
        }
        if (walk.ready && horiz < 0.002) {
            Block below = player.getLocation().getBlock().getRelative(BlockFace.DOWN);
            walk.sound = below.getBlockData().getSoundGroup().getStepSound();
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
        private Sound sound;
    }
}