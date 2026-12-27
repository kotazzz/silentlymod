package dev.silently.config;

import dev.silently.ambient.PhraseLists;
import dev.silently.event.AmbientEvent;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Runtime accessors over {@link SilentlyConfig}. Safe before first load (defaults). */
public final class SilentlySettings {
    private SilentlySettings() {
    }

    public static void applyPhrases() {
        PhraseLists.replaceWindowTitles(stringList(SilentlyConfig.WINDOW_TITLES.get(), List.of("...", "?")));
        PhraseLists.replacePaperLines(stringList(
                SilentlyConfig.PAPER_LINES.get(),
                List.of(
                        "event.silently.paper.why",
                        "event.silently.paper.why_kill",
                        "event.silently.paper.bad"
                )
        ));
        PhraseLists.replaceMobNames(stringList(
                SilentlyConfig.MOB_NAMES.get(),
                List.of(
                        "event.silently.name.watcher",
                        "event.silently.name.not_mob",
                        "event.silently.name.question",
                        "event.silently.name.hello",
                        "event.silently.name.behind",
                        "event.silently.name.friend",
                        "event.silently.name.error",
                        "event.silently.name.quiet"
                )
        ));
    }

    public static boolean ambientEnabled() {
        return SilentlyConfig.AMBIENT_ENABLED.get();
    }

    public static int checkIntervalTicks() {
        return SilentlyConfig.CHECK_INTERVAL_TICKS.get();
    }

    public static int rollChance() {
        return SilentlyConfig.ROLL_CHANCE.get();
    }

    public static int rollAttempts() {
        return SilentlyConfig.ROLL_ATTEMPTS.get();
    }

    public static int nextRollMinSeconds() {
        return Math.min(SilentlyConfig.NEXT_ROLL_MIN_SECONDS.get(), SilentlyConfig.NEXT_ROLL_MAX_SECONDS.get());
    }

    public static int nextRollMaxSeconds() {
        return Math.max(SilentlyConfig.NEXT_ROLL_MIN_SECONDS.get(), SilentlyConfig.NEXT_ROLL_MAX_SECONDS.get());
    }

    public static double guiHitChance() {
        return SilentlyConfig.GUI_HIT_CHANCE.get();
    }

    public static int guiHitCooldownTicks() {
        return SilentlyConfig.GUI_HIT_COOLDOWN_TICKS.get();
    }

    public static boolean eventEnabled(String id) {
        SilentlyConfig.EventEntry entry = SilentlyConfig.EVENTS.get(id);
        return entry == null || entry.enabled().get();
    }

    public static boolean eventEnabled(AmbientEvent event) {
        return eventEnabled(event.id());
    }

    public static int weight(AmbientEvent event) {
        SilentlyConfig.EventEntry entry = SilentlyConfig.EVENTS.get(event.id());
        if (entry == null) {
            return event.ambientWeight();
        }
        int configured = entry.weight().get();
        return configured < 0 ? event.ambientWeight() : configured;
    }

    public static int cooldownTicks(AmbientEvent event) {
        SilentlyConfig.EventEntry entry = SilentlyConfig.EVENTS.get(event.id());
        if (entry == null) {
            return event.ambientCooldownTicks();
        }
        int seconds = entry.cooldownSeconds().get();
        return seconds < 0 ? event.ambientCooldownTicks() : seconds * 20;
    }

    /** Ambient scheduler only: ops / named bypass list. Forced admin commands ignore this. */
    public static boolean canReceiveAmbient(ServerPlayer player) {
        if (!ambientEnabled()) {
            return false;
        }
        if (SilentlyConfig.OPS_BYPASS.get() && player.hasPermissions(SilentlyConfig.OPS_BYPASS_LEVEL.get())) {
            return false;
        }
        String name = player.getGameProfile().getName();
        if (name == null || name.isBlank()) {
            return true;
        }
        String needle = name.toLowerCase(Locale.ROOT);
        for (String entry : SilentlyConfig.BYPASS_PLAYERS.get()) {
            if (entry != null && needle.equals(entry.toLowerCase(Locale.ROOT))) {
                return false;
            }
        }
        return true;
    }

    private static List<String> stringList(List<? extends String> configured, List<String> fallback) {
        if (configured == null || configured.isEmpty()) {
            return fallback;
        }
        List<String> out = new ArrayList<>(configured.size());
        for (String value : configured) {
            if (value != null && !value.isBlank()) {
                out.add(value);
            }
        }
        return out.isEmpty() ? fallback : out;
    }
}
