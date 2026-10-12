package dev.silently.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.silently.ambient.AmbientDirector;
import dev.silently.event.AmbientEvent;
import dev.silently.event.AmbientEvents;
import dev.silently.event.TriggerResult;
import dev.silently.session.SessionTracker;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public final class SilentlyCommands {
    private SilentlyCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("silently")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("event")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("event", StringArgumentType.word())
                                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(AmbientEvents.ids(), builder))
                                                .executes(SilentlyCommands::trigger))))
                        .then(Commands.literal("scheduler")
                                .executes(SilentlyCommands::listTargets))
                        .then(Commands.literal("ambient")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(SilentlyCommands::roll)))
        );
    }

    private static int trigger(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String id = StringArgumentType.getString(context, "event");
        AmbientEvent event = AmbientEvents.get(id);
        if (event == null) {
            context.getSource().sendFailure(Component.translatable("commands.silently.event.unknown", id));
            return 0;
        }
        TriggerResult result = AmbientEvents.trigger(event, player);
        if (!result.success()) {
            context.getSource().sendFailure(result.message());
            return 0;
        }
        context.getSource().sendSuccess(() -> result.message(), false);
        return 1;
    }

    private static int roll(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        if (!AmbientDirector.forceRoll(player)) {
            context.getSource().sendFailure(Component.translatable("commands.silently.ambient.failure"));
            return 0;
        }
        context.getSource().sendSuccess(
                () -> Component.translatable("commands.silently.ambient.success", player.getDisplayName()),
                false
        );
        return 1;
    }

    private static int listTargets(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        List<Component> lines = SessionTracker.status(context.getSource().getServer());
        for (Component line : lines) {
            Component message = line;
            source.sendSuccess(() -> message, false);
        }
        return 1;
    }
}
