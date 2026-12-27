package dev.silently.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.silently.ambient.AmbientDirector;
import dev.silently.config.SilentlySettings;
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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public final class SilentlyCommands {
    private SilentlyCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // Permission level 2+: not suggested to survival clients; looks like unknown command.
        dispatcher.register(
                Commands.literal("silently")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("event")
                                .then(Commands.argument("players", EntityArgument.players())
                                        .then(Commands.argument("event", StringArgumentType.word())
                                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(AmbientEvents.ids(), builder))
                                                .executes(SilentlyCommands::trigger))))
                        .then(Commands.literal("scheduler")
                                .executes(SilentlyCommands::listTargets))
                        .then(Commands.literal("ambient")
                                .then(Commands.argument("players", EntityArgument.players())
                                        .executes(SilentlyCommands::roll)))
                        .then(Commands.literal("events")
                                .executes(SilentlyCommands::listEvents))
                        .then(Commands.literal("reload")
                                .executes(SilentlyCommands::reload))
        );
    }

    private static int trigger(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "players");
        String id = StringArgumentType.getString(context, "event");
        AmbientEvent event = AmbientEvents.get(id);
        if (event == null) {
            context.getSource().sendFailure(Component.translatable("commands.silently.event.unknown", id));
            return 0;
        }
        if (!SilentlySettings.eventEnabled(event)) {
            context.getSource().sendFailure(Component.translatable("commands.silently.event.disabled", id));
            return 0;
        }
        if (targets.isEmpty()) {
            context.getSource().sendFailure(Component.translatable("commands.silently.event.no_targets"));
            return 0;
        }

        int ok = 0;
        int failed = 0;
        Component lastFail = null;
        Component lastOk = null;
        for (ServerPlayer player : targets) {
            TriggerResult result = AmbientEvents.trigger(event, player, true);
            if (result.success()) {
                ok++;
                lastOk = result.message();
            } else {
                failed++;
                lastFail = result.message();
            }
        }

        if (targets.size() == 1) {
            if (ok == 1) {
                Component message = lastOk;
                context.getSource().sendSuccess(() -> message, false);
                return 1;
            }
            context.getSource().sendFailure(lastFail);
            return 0;
        }

        int okFinal = ok;
        int failedFinal = failed;
        context.getSource().sendSuccess(
                () -> Component.translatable("commands.silently.event.batch", id, okFinal, failedFinal),
                false
        );
        return ok > 0 ? 1 : 0;
    }

    private static int roll(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "players");
        if (targets.isEmpty()) {
            context.getSource().sendFailure(Component.translatable("commands.silently.event.no_targets"));
            return 0;
        }

        int ok = 0;
        int skipped = 0;
        ServerPlayer only = targets.size() == 1 ? targets.iterator().next() : null;
        for (ServerPlayer player : targets) {
            if (!SilentlySettings.canReceiveAmbient(player)) {
                skipped++;
                continue;
            }
            if (AmbientDirector.forceRoll(player)) {
                ok++;
            } else {
                skipped++;
            }
        }

        if (only != null) {
            if (ok == 1) {
                context.getSource().sendSuccess(
                        () -> Component.translatable("commands.silently.ambient.success", only.getDisplayName()),
                        false
                );
                return 1;
            }
            if (!SilentlySettings.canReceiveAmbient(only)) {
                context.getSource().sendFailure(Component.translatable(
                        "commands.silently.ambient.immune",
                        only.getDisplayName()
                ));
            } else {
                context.getSource().sendFailure(Component.translatable("commands.silently.ambient.failure"));
            }
            return 0;
        }

        int okFinal = ok;
        int skippedFinal = skipped;
        context.getSource().sendSuccess(
                () -> Component.translatable("commands.silently.ambient.batch", okFinal, skippedFinal),
                false
        );
        return ok > 0 ? 1 : 0;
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

    private static int listEvents(CommandContext<CommandSourceStack> context) {
        List<AmbientEvent> events = new ArrayList<>(AmbientEvents.all());
        events.sort(Comparator.comparing(AmbientEvent::id));
        for (AmbientEvent event : events) {
            boolean enabled = SilentlySettings.eventEnabled(event);
            context.getSource().sendSuccess(
                    () -> Component.translatable(
                            enabled ? "commands.silently.events.enabled" : "commands.silently.events.disabled",
                            event.id(),
                            SilentlySettings.weight(event),
                            SilentlySettings.cooldownTicks(event) / 20
                    ),
                    false
            );
        }
        return 1;
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        SilentlySettings.applyPhrases();
        context.getSource().sendSuccess(() -> Component.translatable("commands.silently.reload.success"), false);
        return 1;
    }
}
