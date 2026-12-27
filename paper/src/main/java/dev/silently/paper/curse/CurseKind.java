package dev.silently.paper.curse;

public enum CurseKind {
    BED("bed"),
    SWALLOW_CHAT("swallow_chat"),
    FAKE_COMMAND("fake_command"),
    GUILT("guilt"),
    FRAGILE("fragile"),
    STEPS("steps"),
    NAMELESS("nameless"),
    DOOR_STUCK("door_stuck"),
    MAP_FOLD("map_fold");

    private final String id;

    CurseKind(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return "commands.silently.curse." + id;
    }
}