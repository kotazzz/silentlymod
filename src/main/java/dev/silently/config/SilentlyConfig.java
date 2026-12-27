package dev.silently.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Server config: ambient cadence, per-event toggles, phrases, bypass list. */
public final class SilentlyConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue AMBIENT_ENABLED;
    public static final ModConfigSpec.IntValue CHECK_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue ROLL_CHANCE;
    public static final ModConfigSpec.IntValue ROLL_ATTEMPTS;
    public static final ModConfigSpec.IntValue NEXT_ROLL_MIN_SECONDS;
    public static final ModConfigSpec.IntValue NEXT_ROLL_MAX_SECONDS;

    public static final ModConfigSpec.BooleanValue OPS_BYPASS;
    public static final ModConfigSpec.IntValue OPS_BYPASS_LEVEL;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BYPASS_PLAYERS;

    public static final ModConfigSpec.DoubleValue GUI_HIT_CHANCE;
    public static final ModConfigSpec.IntValue GUI_HIT_COOLDOWN_TICKS;

    public static final ModConfigSpec.ConfigValue<List<? extends String>> WINDOW_TITLES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PAPER_LINES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> MOB_NAMES;

    public static final Map<String, EventEntry> EVENTS = new LinkedHashMap<>();

    public record EventEntry(
            ModConfigSpec.BooleanValue enabled,
            ModConfigSpec.IntValue weight,
            ModConfigSpec.IntValue cooldownSeconds
    ) {
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("ambient");
        AMBIENT_ENABLED = builder
                .comment("Master switch for the ambient scheduler.")
                .define("enabled", true);
        CHECK_INTERVAL_TICKS = builder
                .comment("How often the scheduler considers one player (ticks).")
                .defineInRange("check_interval_ticks", 20, 1, 20 * 60);
        ROLL_CHANCE = builder
                .comment("On each check, roll 1/N chance to attempt an event (N).")
                .defineInRange("roll_chance", 80, 1, 10_000);
        ROLL_ATTEMPTS = builder
                .comment("Weighted picks to try per successful chance roll.")
                .defineInRange("roll_attempts", 4, 1, 32);
        NEXT_ROLL_MIN_SECONDS = builder
                .comment("Minimum delay before the next ambient attempt for a player.")
                .defineInRange("next_roll_min_seconds", 90, 0, 24 * 60 * 60);
        NEXT_ROLL_MAX_SECONDS = builder
                .comment("Maximum delay before the next ambient attempt for a player.")
                .defineInRange("next_roll_max_seconds", 130, 0, 24 * 60 * 60);
        builder.pop();

        builder.push("permissions");
        OPS_BYPASS = builder
                .comment("Players at or above ops_bypass_level are immune to ambient rolls.")
                .define("ops_bypass", true);
        OPS_BYPASS_LEVEL = builder
                .comment("Permission level treated as immune when ops_bypass is true.")
                .defineInRange("ops_bypass_level", 2, 0, 4);
        BYPASS_PLAYERS = builder
                .comment("Player names (case-insensitive) that never receive ambient events.")
                .defineListAllowEmpty("bypass_players", ArrayList::new, () -> "", value -> value instanceof String);
        builder.pop();

        builder.push("misc");
        GUI_HIT_CHANCE = builder
                .comment("Chance to apply the hit effect when a non-inventory GUI opens.")
                .defineInRange("gui_hit_chance", 0.25D, 0.0D, 1.0D);
        GUI_HIT_COOLDOWN_TICKS = builder
                .comment("Cooldown between automatic GUI hit rolls.")
                .defineInRange("gui_hit_cooldown_ticks", 100, 0, 20 * 60 * 10);
        builder.pop();

        builder.push("phrases");
        WINDOW_TITLES = builder
                .comment("OS window titles for the title event (client mod).")
                .defineList("window_titles", () -> List.of("...", "?"), () -> "", value -> value instanceof String);
        PAPER_LINES = builder
                .comment("Translation keys for guilt paper custom names.")
                .defineList(
                        "paper_lines",
                        () -> List.of(
                                "event.silently.paper.why",
                                "event.silently.paper.why_kill",
                                "event.silently.paper.bad"
                        ),
                        () -> "",
                        value -> value instanceof String
                );
        MOB_NAMES = builder
                .comment("Translation keys for named_mob.")
                .defineList(
                        "mob_names",
                        () -> List.of(
                                "event.silently.name.watcher",
                                "event.silently.name.not_mob",
                                "event.silently.name.question",
                                "event.silently.name.hello",
                                "event.silently.name.behind",
                                "event.silently.name.friend",
                                "event.silently.name.error",
                                "event.silently.name.quiet"
                        ),
                        () -> "",
                        value -> value instanceof String
                );
        builder.pop();

        builder.comment("Per-event toggles. weight/cooldown_seconds of -1 keep the code defaults.")
                .push("events");
        for (String id : EventIds.ALL) {
            builder.push(id);
            ModConfigSpec.BooleanValue enabled = builder.define("enabled", true);
            ModConfigSpec.IntValue weight = builder
                    .comment("-1 = use built-in weight")
                    .defineInRange("weight", -1, -1, 10_000);
            ModConfigSpec.IntValue cooldown = builder
                    .comment("-1 = use built-in cooldown; otherwise seconds")
                    .defineInRange("cooldown_seconds", -1, -1, 24 * 60 * 60);
            EVENTS.put(id, new EventEntry(enabled, weight, cooldown));
            builder.pop();
        }
        builder.pop();

        SPEC = builder.build();
    }

    private SilentlyConfig() {
    }
}
