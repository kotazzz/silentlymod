package dev.silently.paper.event.player;

import dev.silently.paper.PluginLang;
import dev.silently.paper.curse.CurseKind;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import org.bukkit.entity.Player;

public final class SwallowChatEvent implements AmbientEvent {
    public static final String ID = "swallow_chat";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 5;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 25;
    }

    @Override
    public TriggerResult trigger(Player player) {
        CurseQueue.arm(player, CurseKind.SWALLOW_CHAT);
        return TriggerResult.ok(PluginLang.translatableArgs("commands.silently.event.swallow_chat.success"));
    }
}