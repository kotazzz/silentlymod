package dev.silently.ambient;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

public final class PhraseLists {
    private static final List<String> windowTitles = new ArrayList<>(List.of("...", "?"));
    private static final List<String> paperLines = new ArrayList<>(List.of(
            "event.silently.paper.why",
            "event.silently.paper.why_kill",
            "event.silently.paper.bad"
    ));
    private static final List<String> mobNames = new ArrayList<>(List.of(
            "event.silently.name.watcher",
            "event.silently.name.not_mob",
            "event.silently.name.question",
            "event.silently.name.hello",
            "event.silently.name.behind",
            "event.silently.name.friend",
            "event.silently.name.error",
            "event.silently.name.quiet"
    ));

    private PhraseLists() {
    }

    public static void addWindowTitle(String title) {
        windowTitles.add(title);
    }

    public static void addPaperLine(String translationKey) {
        paperLines.add(translationKey);
    }

    public static void addMobName(String translationKey) {
        mobNames.add(translationKey);
    }

    public static void replaceWindowTitles(List<String> values) {
        windowTitles.clear();
        windowTitles.addAll(values);
    }

    public static void replacePaperLines(List<String> values) {
        paperLines.clear();
        paperLines.addAll(values);
    }

    public static void replaceMobNames(List<String> values) {
        mobNames.clear();
        mobNames.addAll(values);
    }

    public static List<String> windowTitles() {
        return List.copyOf(windowTitles);
    }

    public static List<String> paperLines() {
        return List.copyOf(paperLines);
    }

    public static List<String> mobNames() {
        return List.copyOf(mobNames);
    }

    public static String windowTitle(RandomSource random) {
        return pick(windowTitles, random);
    }

    public static String paperLine(RandomSource random) {
        return pick(paperLines, random);
    }

    public static String mobName(RandomSource random) {
        return pick(mobNames, random);
    }

    private static String pick(List<String> values, RandomSource random) {
        return values.get(random.nextInt(values.size()));
    }
}
