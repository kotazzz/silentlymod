package dev.silently.paper.config;

import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.ambient.PhraseLists;
import dev.silently.paper.event.AmbientEvent;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Loaded view of config.yml with ambient / event / phrase / permission settings. */
public final class PluginConfig {
    private boolean ambientEnabled = true;
    private int checkIntervalTicks = 20;
    private int rollChance = 80;
    private int rollAttempts = 4;
    private int nextRollMinSeconds = 90;
    private int nextRollMaxSeconds = 130;
    private boolean requireAmbientPermission = true;
    private boolean checkEventPermission = true;
    private final List<String> bypassPlayers = new ArrayList<>();
    private double guiHitChance = 0.25D;
    private int guiHitCooldownTicks = 100;
    private final Map<String, EventSettings> events = new HashMap<>();

    public record EventSettings(boolean enabled, int weight, int cooldownSeconds) {
    }

    public void load(SilentlyPaperPlugin plugin) {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        ambientEnabled = config.getBoolean("ambient.enabled", true);
        checkIntervalTicks = Math.max(1, config.getInt("ambient.check-interval-ticks", 20));
        rollChance = Math.max(1, config.getInt("ambient.roll-chance", 80));
        rollAttempts = Math.max(1, config.getInt("ambient.roll-attempts", 4));
        nextRollMinSeconds = config.getInt("ambient.next-roll-min-seconds", 90);
        nextRollMaxSeconds = config.getInt("ambient.next-roll-max-seconds", 130);
        if (nextRollMaxSeconds < nextRollMinSeconds) {
            int swap = nextRollMinSeconds;
            nextRollMinSeconds = nextRollMaxSeconds;
            nextRollMaxSeconds = swap;
        }

        requireAmbientPermission = config.getBoolean("permissions.require-ambient-permission", true);
        checkEventPermission = config.getBoolean("permissions.check-event-permission", true);
        bypassPlayers.clear();
        for (String name : config.getStringList("permissions.bypass-players")) {
            if (name != null && !name.isBlank()) {
                bypassPlayers.add(name.toLowerCase(Locale.ROOT));
            }
        }

        guiHitChance = clamp01(config.getDouble("misc.gui-hit-chance", 0.25D));
        guiHitCooldownTicks = Math.max(0, config.getInt("misc.gui-hit-cooldown-ticks", 100));

        events.clear();
        ConfigurationSection section = config.getConfigurationSection("events");
        for (String id : EventIds.ALL) {
            boolean enabled = true;
            int weight = -1;
            int cooldown = -1;
            if (section != null) {
                ConfigurationSection event = section.getConfigurationSection(id);
                if (event != null) {
                    enabled = event.getBoolean("enabled", true);
                    weight = event.getInt("weight", -1);
                    cooldown = event.getInt("cooldown-seconds", -1);
                }
            }
            events.put(id, new EventSettings(enabled, weight, cooldown));
        }

        List<String> paperLines = nonBlank(config.getStringList("phrases.paper-lines"));
        if (paperLines.isEmpty()) {
            paperLines = List.of(
                    "event.silently.paper.why",
                    "event.silently.paper.why_kill",
                    "event.silently.paper.bad"
            );
        }
        List<String> mobNames = nonBlank(config.getStringList("phrases.mob-names"));
        if (mobNames.isEmpty()) {
            mobNames = List.of(
                    "event.silently.name.watcher",
                    "event.silently.name.not_mob",
                    "event.silently.name.question",
                    "event.silently.name.hello",
                    "event.silently.name.behind",
                    "event.silently.name.friend",
                    "event.silently.name.error",
                    "event.silently.name.quiet"
            );
        }
        PhraseLists.replacePaperLines(paperLines);
        PhraseLists.replaceMobNames(mobNames);
    }

    public boolean ambientEnabled() {
        return ambientEnabled;
    }

    public int checkIntervalTicks() {
        return checkIntervalTicks;
    }

    public int rollChance() {
        return rollChance;
    }

    public int rollAttempts() {
        return rollAttempts;
    }

    public int nextRollMinSeconds() {
        return nextRollMinSeconds;
    }

    public int nextRollMaxSeconds() {
        return nextRollMaxSeconds;
    }

    public double guiHitChance() {
        return guiHitChance;
    }

    public int guiHitCooldownTicks() {
        return guiHitCooldownTicks;
    }

    public boolean eventEnabled(String id) {
        EventSettings settings = events.get(id);
        return settings == null || settings.enabled();
    }

    public boolean eventEnabled(AmbientEvent event) {
        return eventEnabled(event.id());
    }

    public int weight(AmbientEvent event) {
        EventSettings settings = events.get(event.id());
        if (settings == null || settings.weight() < 0) {
            return event.ambientWeight();
        }
        return settings.weight();
    }

    public int cooldownTicks(AmbientEvent event) {
        EventSettings settings = events.get(event.id());
        if (settings == null || settings.cooldownSeconds() < 0) {
            return event.ambientCooldownTicks();
        }
        return settings.cooldownSeconds() * 20;
    }

    public boolean canReceiveAmbient(Player player) {
        if (!ambientEnabled) {
            return false;
        }
        if (player.hasPermission("silently.bypass")) {
            return false;
        }
        String name = player.getName();
        if (name != null && bypassPlayers.contains(name.toLowerCase(Locale.ROOT))) {
            return false;
        }
        if (requireAmbientPermission && !player.hasPermission("silently.ambient")) {
            return false;
        }
        return true;
    }

    public boolean canReceiveEvent(Player player, String eventId) {
        if (!canReceiveAmbient(player)) {
            return false;
        }
        if (!eventEnabled(eventId)) {
            return false;
        }
        if (checkEventPermission && !player.hasPermission("silently.ambient." + eventId)) {
            return false;
        }
        return true;
    }

    private static double clamp01(double value) {
        if (value < 0.0D) {
            return 0.0D;
        }
        if (value > 1.0D) {
            return 1.0D;
        }
        return value;
    }

    private static List<String> nonBlank(List<String> values) {
        List<String> out = new ArrayList<>();
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                out.add(value);
            }
        }
        return out;
    }
}
