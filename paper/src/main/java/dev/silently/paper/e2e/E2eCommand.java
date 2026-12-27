package dev.silently.paper.e2e;

import dev.silently.paper.PluginLang;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Optional container open/close helper for screen-related events. */
public final class E2eCommand {
    private E2eCommand() {
    }

    public static void run(CommandSourceStack stack, String[] args) {
        CommandSender sender = stack.getSender();
        if (!(sender instanceof Player player)) {
            sender.sendMessage(PluginLang.translatableArgs("commands.silently.e2e.missing"));
            return;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("close")) {
            player.closeInventory();
            player.sendMessage(PluginLang.translatableArgs("commands.silently.e2e.closed"));
            return;
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("open")) {
            int x;
            int y;
            int z;
            try {
                x = Integer.parseInt(args[1]);
                y = Integer.parseInt(args[2]);
                z = Integer.parseInt(args[3]);
            } catch (NumberFormatException exception) {
                player.sendMessage(PluginLang.translatableArgs("commands.silently.e2e.usage"));
                return;
            }
            Block block = player.getWorld().getBlockAt(x, y, z);
            if (!(block.getState() instanceof Container container)) {
                player.sendMessage(PluginLang.translatableArgs("commands.silently.e2e.not_container"));
                return;
            }
            player.openInventory(container.getInventory());
            player.sendMessage(PluginLang.translatableArgs("commands.silently.e2e.opened"));
            return;
        }
        player.sendMessage(PluginLang.translatableArgs("commands.silently.e2e.usage"));
    }
}