package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.EventParity;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.session.ActiveSession;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class LookNudgeEvent implements AmbientEvent {
    public static final String ID = "look_nudge";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 7;
    }

    @Override
    public EventParity parity() {
        return EventParity.DEGRADED;
    }

    @Override
    public TriggerResult trigger(Player player) {
        float magnitude = 10.0F + ThreadLocalRandom.current().nextFloat() * 10.0F;
        float angle = ThreadLocalRandom.current().nextFloat() * (float) (Math.PI * 2.0);
        float yawDelta = (float) Math.cos(angle) * magnitude;
        float pitchDelta = (float) Math.sin(angle) * magnitude;
        return TriggerResult.ok(
                PluginLang.translatableArgs("commands.silently.event.look_nudge.degraded"),
                new LookNudgeSession(player.getWorld(), player.getUniqueId(), yawDelta, pitchDelta)
        );
    }

    private static final class LookNudgeSession implements ActiveSession {
        private final World world;
        private final UUID playerId;
        private final float yawDelta;
        private final float pitchDelta;
        private float originalYaw;
        private float originalPitch;
        private boolean nudged;
        private int ticks;

        private LookNudgeSession(World world, UUID playerId, float yawDelta, float pitchDelta) {
            this.world = world;
            this.playerId = playerId;
            this.yawDelta = yawDelta;
            this.pitchDelta = pitchDelta;
        }

        @Override
        public String eventId() {
            return ID;
        }

        @Override
        public UUID playerId() {
            return playerId;
        }

        @Override
        public void onStart() {
            Player player = player();
            if (player == null) {
                return;
            }
            Location loc = player.getLocation();
            originalYaw = loc.getYaw();
            originalPitch = loc.getPitch();
            Location nudged = loc.clone();
            nudged.setYaw(wrapYaw(originalYaw + yawDelta));
            nudged.setPitch(clampPitch(originalPitch + pitchDelta));
            player.teleport(nudged);
            this.nudged = true;
        }

        @Override
        public void onStop() {
            if (!nudged) {
                return;
            }
            Player player = player();
            if (player == null) {
                return;
            }
            Location loc = player.getLocation();
            loc.setYaw(originalYaw);
            loc.setPitch(originalPitch);
            player.teleport(loc);
            Vector velocity = player.getVelocity();
            player.setVelocity(velocity);
        }

        @Override
        public void tick() {
            ticks++;
        }

        @Override
        public boolean isFinished() {
            return ticks >= 1;
        }

        @Override
        public void appendStatus(List<Component> lines) {
        }

        private Player player() {
            Player online = Bukkit.getPlayer(playerId);
            if (online != null && online.isOnline() && online.getWorld().equals(world)) {
                return online;
            }
            return null;
        }

        private static float wrapYaw(float yaw) {
            while (yaw <= -180.0F) {
                yaw += 360.0F;
            }
            while (yaw > 180.0F) {
                yaw -= 360.0F;
            }
            return yaw;
        }

        private static float clampPitch(float pitch) {
            return Math.max(-90.0F, Math.min(90.0F, pitch));
        }
    }
}