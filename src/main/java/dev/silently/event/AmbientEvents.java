package dev.silently.event;

import dev.silently.event.entity.ArmorFloatEvent;
import dev.silently.event.entity.ArmorLookEvent;
import dev.silently.event.entity.GuiltPaperEvent;
import dev.silently.event.entity.MobLookUpEvent;
import dev.silently.event.entity.NamedMobEvent;
import dev.silently.event.player.BadPingEvent;
import dev.silently.event.player.BedWatchedEvent;
import dev.silently.event.player.DoorStuckEvent;
import dev.silently.event.player.DoubleTabEvent;
import dev.silently.event.player.EmptyHandEvent;
import dev.silently.event.player.ExtraStepsEvent;
import dev.silently.event.player.FakeCommandEvent;
import dev.silently.event.player.FragileToolEvent;
import dev.silently.event.player.HiddenSkyEvent;
import dev.silently.event.player.HungerDrainEvent;
import dev.silently.event.player.LookNudgeEvent;
import dev.silently.event.player.MapFoldEvent;
import dev.silently.event.player.NamelessContainerEvent;
import dev.silently.event.player.PhantomAnimalEvent;
import dev.silently.event.player.SilentHurtEvent;
import dev.silently.event.player.StackedEvent;
import dev.silently.event.player.SwallowChatEvent;
import dev.silently.event.player.TabPingEvent;
import dev.silently.event.player.VillagerHmmEvent;
import dev.silently.event.world.BellRingEvent;
import dev.silently.event.world.BreakSoundEvent;
import dev.silently.event.world.CampfireEvent;
import dev.silently.event.world.CandleDimEvent;
import dev.silently.event.world.ChestLidEvent;
import dev.silently.event.world.ComposterSoundEvent;
import dev.silently.event.world.DeathPuffEvent;
import dev.silently.event.world.DoorSoundEvent;
import dev.silently.event.world.DoorToggleEvent;
import dev.silently.event.world.FrameRotateEvent;
import dev.silently.event.world.GhostLightEvent;
import dev.silently.event.world.GrazedGrassEvent;
import dev.silently.event.world.LeavesVanishEvent;
import dev.silently.event.world.LecternTurnEvent;
import dev.silently.event.world.LightFlickerEvent;
import dev.silently.event.world.MinecartSoundEvent;
import dev.silently.event.world.NoteBlockHitEvent;
import dev.silently.event.world.PhantomRecordEvent;
import dev.silently.event.world.ShyLightEvent;
import dev.silently.event.world.SwitchSoundEvent;
import dev.silently.SilentlyMod;
import dev.silently.session.SessionTracker;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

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
        return byId.keySet();
    }

    public static Collection<AmbientEvent> all() {
        return byId.values();
    }

    public static void touch() {
        ids();
    }

    public static TriggerResult trigger(AmbientEvent event, ServerPlayer player) {
        return trigger(event, player, false);
    }

    public static TriggerResult trigger(AmbientEvent event, ServerPlayer player, boolean logFailure) {
        TriggerResult result = event.trigger(player);
        result.session().ifPresent(SessionTracker::start);
        log(event.id(), player.getGameProfile().getName(), result.success(), logFailure);
        return result;
    }

    public static void log(String eventId, String playerName, boolean success, boolean logFailure) {
        if (success) {
            SilentlyMod.LOGGER.info("Silently event {} for {}", eventId, playerName);
            return;
        }
        if (logFailure) {
            SilentlyMod.LOGGER.info("Silently event {} for {} failed", eventId, playerName);
            return;
        }
        SilentlyMod.LOGGER.debug("Silently event {} for {} failed", eventId, playerName);
    }
}
