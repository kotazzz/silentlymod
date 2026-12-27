package dev.silently.paper.event;

import dev.silently.paper.PluginLang;
import dev.silently.paper.query.NearbySigns;
import dev.silently.paper.query.SignTexts;
import net.kyori.adventure.text.Component;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class SignQuestionEvent implements AmbientEvent {
    public static final String ID = "sign";
    public static final int RADIUS = 32;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public TriggerResult trigger(Player player) {
        Sign sign = NearbySigns.findWithText(player, RADIUS, ThreadLocalRandom.current());
        if (sign == null || !SignTexts.replaceRandomNonSpace(sign, Side.FRONT, ThreadLocalRandom.current())) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.sign.failure", PluginLang.num(RADIUS)));
        }
        var block = sign.getBlock().getLocation();
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.sign.success",
                PluginLang.num(block.getBlockX()),
                PluginLang.num(block.getBlockY()),
                PluginLang.num(block.getBlockZ())
        ));
    }
}