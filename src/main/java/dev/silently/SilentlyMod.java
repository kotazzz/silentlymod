package dev.silently;

import com.mojang.logging.LogUtils;
import dev.silently.ambient.AmbientDirector;
import dev.silently.client.SilentlyClient;
import dev.silently.command.SilentlyCommands;
import dev.silently.curse.CurseQueue;
import dev.silently.event.GuiHit;
import dev.silently.item.RenamedItems;
import dev.silently.network.SilentlyPayloads;
import dev.silently.session.FurnaceLitSession;
import dev.silently.session.MobStareSession;
import dev.silently.session.SessionTracker;
import dev.silently.session.TorchSwapSession;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;

@Mod(SilentlyMod.MOD_ID)
public class SilentlyMod {
    public static final String MOD_ID = "silently";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SilentlyMod(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(SilentlyPayloads::register);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(SilentlyMod::onClientSetup);
        }
        SessionTracker.register();
        MobStareSession.register();
        RenamedItems.register();
        FurnaceLitSession.register();
        TorchSwapSession.register();
        GuiHit.register();
        CurseQueue.register();
        AmbientDirector.register();
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, SilentlyMod::registerCommands);
        LOGGER.info("Silently loaded");
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        SilentlyClient.register();
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        SilentlyCommands.register(event.getDispatcher());
        event.getDispatcher().register(
                Commands.literal("test")
                        .executes(context -> {
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("commands.silently.test.success"),
                                    false
                            );
                            return 1;
                        })
        );
    }
}
