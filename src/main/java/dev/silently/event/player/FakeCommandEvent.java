package dev.silently.event.player;

import com.mojang.brigadier.ParseResults;
import dev.silently.curse.CurseKind;
import dev.silently.curse.CurseQueue;
import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public final class FakeCommandEvent implements AmbientEvent {
    public static final String ID = "fake_command";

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
    public TriggerResult trigger(ServerPlayer player) {
        CurseQueue.arm(player, CurseKind.FAKE_COMMAND);
        return TriggerResult.ok(Component.translatable("commands.silently.event.fake_command.success"));
    }

    public static void reply(ServerPlayer player, String text) {
        String message = text == null ? "" : text.trim();
        if (message.startsWith("/")) {
            message = message.substring(1).trim();
        }
        if (message.isEmpty()) {
            return;
        }
        if (message.length() > 256) {
            message = message.substring(0, 256);
        }
        CommandSourceStack source = player.createCommandSourceStack();
        Commands commands = player.getServer().getCommands();
        ParseResults<CommandSourceStack> parse = commands.getDispatcher().parse(message, source);
        boolean wouldRun = parse.getExceptions().isEmpty()
                && !parse.getReader().canRead()
                && !parse.getContext().getNodes().isEmpty();
        if (!wouldRun) {
            commands.performPrefixedCommand(source, message);
            return;
        }
        source.sendFailure(Component.translatable("command.unknown.command"));
        MutableComponent context = Component.empty().withStyle(ChatFormatting.GRAY).append(message);
        context.append(Component.translatable("command.context.here").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        source.sendFailure(context);
    }
}
