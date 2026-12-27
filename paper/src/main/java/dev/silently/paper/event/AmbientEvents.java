package dev.silently.paper.event;

import dev.silently.paper.event.entity.ArmorFloatEvent;
import dev.silently.paper.event.entity.ArmorLookEvent;
import dev.silently.paper.event.entity.GuiltPaperEvent;
import dev.silently.paper.event.entity.MobLookUpEvent;
import dev.silently.paper.event.entity.NamedMobEvent;
import dev.silently.paper.event.player.BadPingEvent;
import dev.silently.paper.event.player.BedWatchedEvent;
import dev.silently.paper.event.player.DoorStuckEvent;
import dev.silently.paper.event.player.DoubleTabEvent;
import dev.silently.paper.event.player.EmptyHandEvent;
import dev.silently.paper.event.player.ExtraStepsEvent;
import dev.silently.paper.event.player.FakeCommandEvent;
import dev.silently.paper.event.player.FragileToolEvent;
import dev.silently.paper.event.player.HiddenSkyEvent;
import dev.silently.paper.event.player.HungerDrainEvent;
import dev.silently.paper.event.player.LookNudgeEvent;
import dev.silently.paper.event.player.MapFoldEvent;
import dev.silently.paper.event.player.NamelessContainerEvent;
import dev.silently.paper.event.player.PhantomAnimalEvent;
import dev.silently.paper.event.player.SilentHurtEvent;
import dev.silently.paper.event.player.StackedEvent;
import dev.silently.paper.event.player.SwallowChatEvent;
import dev.silently.paper.event.player.TabPingEvent;
import dev.silently.paper.event.player.VillagerHmmEvent;
import dev.silently.paper.event.world.BellRingEvent;
import dev.silently.paper.event.world.BreakSoundEvent;
import dev.silently.paper.event.world.CampfireEvent;
import dev.silently.paper.event.world.CandleDimEvent;
import dev.silently.paper.event.world.ChestLidEvent;
import dev.silently.paper.event.world.ComposterSoundEvent;
import dev.silently.paper.event.world.DeathPuffEvent;
import dev.silently.paper.event.world.DoorSoundEvent;
import dev.silently.paper.event.world.DoorToggleEvent;
import dev.silently.paper.event.world.FrameRotateEvent;
import dev.silently.paper.event.world.GhostLightEvent;
import dev.silently.paper.event.world.GrazedGrassEvent;
import dev.silently.paper.event.world.LeavesVanishEvent;
import dev.silently.paper.event.world.LecternTurnEvent;
import dev.silently.paper.event.world.LightFlickerEvent;
import dev.silently.paper.event.world.MinecartSoundEvent;
import dev.silently.paper.event.world.NoteBlockHitEvent;
import dev.silently.paper.event.world.PhantomRecordEvent;
import dev.silently.paper.event.world.ShyLightEvent;
import dev.silently.paper.event.world.SwitchSoundEvent;
import dev.silently.paper.SilentlyPaperPlugin;
import dev.silently.paper.session.SessionTracker;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

public final class AmbientEvents {
    private static final Map<String, AmbientEvent> byId = new LinkedHashMap<>();

    static {
        register(new SignQuestionEvent());
        register(new MobStareEvent());
        register(new InventoryMoveEvent());
        register(new ItemRenameEvent());
        register(new FurnaceLitEvent());
        register(new TorchSwapEvent());
        register(new GuiHitEvent());
        register(new WindowTitleEvent());
        register(new FrameRotateEvent());
        register(new BreakSoundEvent());
        register(new DoorSoundEvent());
        register(new DoorToggleEvent());
        register(new SwitchSoundEvent());
        register(new ArmorLookEvent());
        register(new HungerDrainEvent());
        register(new SilentHurtEvent());
        register(new MobLookUpEvent());
        register(new PhantomAnimalEvent());
        register(new GhostLightEvent());
        register(new DeathPuffEvent());
        register(new GrazedGrassEvent());
        register(new BedWatchedEvent());
        register(new ExtraStepsEvent());
        register(new ArmorFloatEvent());
        register(new LookNudgeEvent());
        register(new SwallowChatEvent());
        register(new GuiltPaperEvent());
        register(new FragileToolEvent());
        register(new HiddenSkyEvent());
        register(new NamedMobEvent());
        register(new FakeCommandEvent());
        register(new DoubleTabEvent());
        register(new NamelessContainerEvent());
        register(new LeavesVanishEvent());
        register(new PhantomRecordEvent());
        register(new ChestLidEvent());
        register(new ComposterSoundEvent());
        register(new CampfireEvent());
        register(new NoteBlockHitEvent());
        register(new BellRingEvent());
        register(new LecternTurnEvent());
        register(new CandleDimEvent());
        register(new ShyLightEvent());
        register(new LightFlickerEvent());
        register(new HotbarNudgeEvent());
        register(new EmptyHandEvent());
        register(new StackedEvent());
        register(new VillagerHmmEvent());
        register(new MinecartSoundEvent());
        register(new DoorStuckEvent());
        register(new MapFoldEvent());
        register(new TabPingEvent());
        register(new BadPingEvent());
    }

    private AmbientEvents() {
    }

    private static void register(AmbientEvent event) {
        AmbientEvent previous = byId.putIfAbsent(event.id(), event);
        if (previous != null) {
            throw new IllegalStateException("Duplicate event id: " + event.id());
        }
    }

    public static AmbientEvent get(String id) {
        return byId.get(id);
    }

    public static Collection<String> ids() {
        return Collections.unmodifiableSet(byId.keySet());
    }

    public static Collection<AmbientEvent> all() {
        return Collections.unmodifiableCollection(byId.values());
    }

    public static void touch() {
        ids();
    }

    public static TriggerResult trigger(AmbientEvent event, Player player) {
        return trigger(event, player, false);
    }

    public static TriggerResult trigger(AmbientEvent event, Player player, boolean logFailure) {
        TriggerResult result = event.trigger(player);
        result.session().ifPresent(SessionTracker::start);
        log(event.id(), player.getName(), result.success(), logFailure);
        return result;
    }

    public static void log(String eventId, String playerName, boolean success, boolean logFailure) {
        Logger logger = logger();
        if (success) {
            logger.info("Silently event " + eventId + " for " + playerName);
            return;
        }
        if (logFailure) {
            logger.info("Silently event " + eventId + " for " + playerName + " failed");
            return;
        }
        logger.fine("Silently event " + eventId + " for " + playerName + " failed");
    }

    private static Logger logger() {
        SilentlyPaperPlugin plugin = SilentlyPaperPlugin.get();
        return plugin == null ? Bukkit.getLogger() : plugin.getLogger();
    }
}