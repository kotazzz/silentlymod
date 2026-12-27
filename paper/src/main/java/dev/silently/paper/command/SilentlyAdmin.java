package dev.silently.paper.command;

import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

/** Admin gate: no leakage to default players (vanilla unknown-command via Brigadier requires). */
public final class SilentlyAdmin {
    public static final String PERMISSION = "silently.admin";

    private SilentlyAdmin() {
    }

    public static boolean allowed(CommandSender sender) {
        if (sender instanceof ConsoleCommandSender) {
            return true;
        }
        return sender.hasPermission(PERMISSION);
    }

    public static boolean allowed(io.papermc.paper.command.brigadier.CommandSourceStack source) {
        return allowed(source.getSender());
    }

    /** Targets never see admin feedback; only the operator does. */
    public static void tell(CommandSender sender, net.kyori.adventure.text.Component message) {
        if (sender instanceof Player player && !allowed(player)) {
            return;
        }
        sender.sendMessage(message);
    }
}
