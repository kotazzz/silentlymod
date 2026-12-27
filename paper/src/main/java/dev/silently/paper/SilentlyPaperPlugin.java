package dev.silently.paper;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.silently.paper.ambient.AmbientDirector;
import dev.silently.paper.command.SilentlyAdmin;
import dev.silently.paper.config.EventIds;
import dev.silently.paper.config.PluginConfig;
import dev.silently.paper.curse.CurseQueue;
import dev.silently.paper.e2e.E2eCommand;
import dev.silently.paper.e2e.E2eSession;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.AmbientEvents;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.event.player.DoorStuckEvent;
import dev.silently.paper.event.player.ExtraStepsEvent;
import dev.silently.paper.event.player.MapFoldEvent;
import dev.silently.paper.inventory.FakeSlots;
import dev.silently.paper.item.RenamedItems;
import dev.silently.paper.listener.CurseListeners;
import dev.silently.paper.session.PhantomRecordSession;
import dev.silently.paper.session.SessionTracker;
import dev.silently.paper.session.TimedBlockSession;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class SilentlyPaperPlugin extends JavaPlugin implements Listener {
    private static SilentlyPaperPlugin instance;

    private BukkitTask tickTask;
    private CurseListeners curseListeners;
    private final PluginConfig settings = new PluginConfig();
    private String e2ePlayer = "";

    public SilentlyPaperPlugin() {
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            String name = getConfig().getString("e2e-player", "");
            if (name != null && !name.isBlank()) {
                event.registrar().register(
                        "silently-e2e",
                        "Headless E2E helper (not for production).",
                        E2eCommand::run
                );
            }
            // requires() hides /silently from clients without silently.admin (no tab, looks like unknown).
            event.registrar().register(
                    Commands.literal("silently")
                            .requires(SilentlyAdmin::allowed)
                            .then(Commands.literal("event")
                                    .then(Commands.argument("players", ArgumentTypes.players())
                                            .then(Commands.argument("event", StringArgumentType.word())
                                                    .suggests((ctx, builder) -> {
                                                        for (String id : AmbientEvents.ids()) {
                                                            builder.suggest(id);
                                                        }
                                                        return builder.buildFuture();
                                                    })
                                                    .executes(ctx -> triggerEvent(ctx.getSource(), ctx)))))
                            .then(Commands.literal("ambient")
                                    .then(Commands.argument("players", ArgumentTypes.players())
                                            .executes(ctx -> rollAmbient(ctx.getSource(), ctx))))
                            .then(Commands.literal("scheduler")
                                    .executes(ctx -> listScheduler(ctx.getSource())))
                            .then(Commands.literal("events")
                                    .executes(ctx -> listEvents(ctx.getSource())))
                            .then(Commands.literal("reload")
                                    .executes(ctx -> reload(ctx.getSource())))
                            .build()
            );
        });
    }

    public static SilentlyPaperPlugin get() {
        return instance;
    }

    public PluginConfig settings() {
        return settings;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        registerPermissions();
        settings.load(this);
        e2ePlayer = getConfig().getString("e2e-player", "");
        if (e2ePlayer == null) {
            e2ePlayer = "";
        }
        PluginLang.install(this);
        RenamedItems.init(this);
        curseListeners = new CurseListeners(this);
        getServer().getPluginManager().registerEvents(curseListeners, this);
        PhantomRecordSession.register(this);
        TimedBlockSession.register(this);
        AmbientEvents.touch();
        getServer().getPluginManager().registerEvents(this, this);
        tickTask = Bukkit.getScheduler().runTaskTimer(this, this::onTick, 1L, 1L);
        if (!Bukkit.getWorlds().isEmpty()) {
            worldReady();
        }
        getLogger().info("Silently Paper loaded");
    }

    @Override
    public void onDisable() {
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
        SessionTracker.stopAll();
        FakeSlots.clear();
        DoorStuckEvent.clear();
        MapFoldEvent.clear();
        CurseQueue.clearAll();
        AmbientDirector.clear();
        E2eSession.remove();
        PluginLang.uninstall();
        instance = null;
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        worldReady();
    }

    private void worldReady() {
        if (!e2ePlayer.isBlank()) {
            String name = e2ePlayer;
            Bukkit.getScheduler().runTask(this, () -> E2eSession.spawn(name));
        }
    }

    private void onTick() {
        E2eSession.tick();
        SessionTracker.tick();
        ExtraStepsEvent.tickAll(this);
        RenamedItems.tickAll();
        FakeSlots.tickAll();
        DoorStuckEvent.tickAll();
        MapFoldEvent.tickAll();
        curseListeners.tick();
        AmbientDirector.onTick();
    }

    private void registerPermissions() {
        PluginManager manager = getServer().getPluginManager();
        addPermission(manager, SilentlyAdmin.PERMISSION, "Staff-only Silently commands", PermissionDefault.OP);
        addPermission(manager, "silently.bypass", "Immune to ambient rolls", PermissionDefault.OP);
        addPermission(manager, "silently.ambient", "Can receive ambient events", PermissionDefault.TRUE);
        for (String id : EventIds.ALL) {
            addPermission(
                    manager,
                    "silently.ambient." + id,
                    "Can receive ambient event " + id,
                    PermissionDefault.TRUE
            );
        }
    }

    private static void addPermission(PluginManager manager, String name, String description, PermissionDefault def) {
        if (manager.getPermission(name) != null) {
            return;
        }
        manager.addPermission(new Permission(name, description, def));
    }

    private static List<Player> resolvePlayers(
            CommandSourceStack source,
            com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx
    ) throws CommandSyntaxException {
        PlayerSelectorArgumentResolver resolver = ctx.getArgument("players", PlayerSelectorArgumentResolver.class);
        return resolver.resolve(source);
    }

    private static int triggerEvent(CommandSourceStack source, com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
            throws CommandSyntaxException {
        List<Player> targets = resolvePlayers(source, ctx);
        String id = StringArgumentType.getString(ctx, "event");
        AmbientEvent event = AmbientEvents.get(id);
        CommandSender sender = source.getSender();
        if (event == null) {
            SilentlyAdmin.tell(sender, PluginLang.translatableArgs("commands.silently.event.unknown", id));
            return 0;
        }
        PluginConfig config = get().settings();
        if (!config.eventEnabled(event)) {
            SilentlyAdmin.tell(sender, PluginLang.translatableArgs("commands.silently.event.disabled", id));
            return 0;
        }
        if (targets.isEmpty()) {
            SilentlyAdmin.tell(sender, PluginLang.translatableArgs("commands.silently.event.no_targets"));
            return 0;
        }

        int ok = 0;
        int failed = 0;
        Component lastFail = null;
        Component lastOk = null;
        for (Player player : targets) {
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
                SilentlyAdmin.tell(sender, lastOk);
                return Command.SINGLE_SUCCESS;
            }
            SilentlyAdmin.tell(sender, lastFail);
            return 0;
        }

        SilentlyAdmin.tell(sender, PluginLang.translatableArgs(
                "commands.silently.event.batch",
                id,
                ok,
                failed
        ));
        return ok > 0 ? Command.SINGLE_SUCCESS : 0;
    }

    private static int rollAmbient(CommandSourceStack source, com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
            throws CommandSyntaxException {
        List<Player> targets = resolvePlayers(source, ctx);
        CommandSender sender = source.getSender();
        if (targets.isEmpty()) {
            SilentlyAdmin.tell(sender, PluginLang.translatableArgs("commands.silently.event.no_targets"));
            return 0;
        }

        int ok = 0;
        int skipped = 0;
        for (Player player : targets) {
            if (!get().settings().canReceiveAmbient(player)) {
                skipped++;
                continue;
            }
            if (AmbientDirector.forceRoll(player)) {
                ok++;
            } else {
                skipped++;
            }
        }

        if (targets.size() == 1) {
            Player only = targets.getFirst();
            if (ok == 1) {
                SilentlyAdmin.tell(sender, PluginLang.translatableArgs(
                        "commands.silently.ambient.success",
                        only.displayName()
                ));
                return Command.SINGLE_SUCCESS;
            }
            if (!get().settings().canReceiveAmbient(only)) {
                SilentlyAdmin.tell(sender, PluginLang.translatableArgs(
                        "commands.silently.ambient.immune",
                        only.displayName()
                ));
            } else {
                SilentlyAdmin.tell(sender, PluginLang.translatableArgs("commands.silently.ambient.failure"));
            }
            return 0;
        }

        SilentlyAdmin.tell(sender, PluginLang.translatableArgs(
                "commands.silently.ambient.batch",
                ok,
                skipped
        ));
        return ok > 0 ? Command.SINGLE_SUCCESS : 0;
    }

    private static int listScheduler(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        for (Component line : SessionTracker.status(Bukkit.getServer())) {
            SilentlyAdmin.tell(sender, line);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int listEvents(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        PluginConfig config = get().settings();
        List<AmbientEvent> events = new ArrayList<>(AmbientEvents.all());
        events.sort(Comparator.comparing(AmbientEvent::id));
        for (AmbientEvent event : events) {
            boolean enabled = config.eventEnabled(event);
            SilentlyAdmin.tell(sender, PluginLang.translatableArgs(
                    enabled ? "commands.silently.events.enabled" : "commands.silently.events.disabled",
                    event.id(),
                    config.weight(event),
                    config.cooldownTicks(event) / 20
            ));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int reload(CommandSourceStack source) {
        SilentlyPaperPlugin plugin = get();
        plugin.settings.load(plugin);
        plugin.e2ePlayer = plugin.getConfig().getString("e2e-player", "");
        if (plugin.e2ePlayer == null) {
            plugin.e2ePlayer = "";
        }
        SilentlyAdmin.tell(source.getSender(), PluginLang.translatableArgs("commands.silently.reload.success"));
        return Command.SINGLE_SUCCESS;
    }
}
