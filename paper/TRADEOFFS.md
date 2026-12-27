# Paper 26.3 tradeoffs

Tested on Paper 26.3 build **277** (Minecraft 26.3), plugin `silently-paper-1.0.0`, JDK 25. Isolated server: `run/paper-26.3/`, `online-mode=false`, game port **25581**, RCON **25582**. Headless E2E player `SilentlyBot` + `tools/paper_e2e_checklist.py`. The last automated pass on 27.12.2026 covered all **53** events with **fail=0**. Results: [E2E_CHECKLIST.md](E2E_CHECKLIST.md). Spigot-only servers are out of scope.

`full` means the event matches the NeoForge mod for a real player on Paper. `degraded` means the event runs and the difference is documented below. `unsupported` means the event is registered and returns an explicit failure reason; it does not pretend to work.

## Matrix

| Event | Status | Note |
| --- | --- | --- |
| `sign` | full | Sign side text char → `?` |
| `stare` | full | Mobs look at player for a timed session |
| `inventory` | full | Real inventory slot swap + update |
| `rename` | degraded | See rename below |
| `furnace` | full | Lit without fuel; clears on GUI close |
| `torch` | full | Torch → redstone; restore after look/break |
| `hit` | full | Knockback + hurt sound |
| `title` | unsupported | OS window title |
| `frame` | full | Item frame rotation ±1 |
| `break_sound` | full | Break sound at offset |
| `door_sound` | full | Door/trapdoor sound only |
| `door` | full | Toggle wooden door/trapdoor |
| `switch_sound` | full | Button/lever click sound only |
| `armor_look` | full | Armor stands yaw toward player |
| `hunger` | full | −3 food over ~2 s |
| `silent_hurt` | full | −2 health via `setHealth` |
| `look_up` | full | Mob frozen looking up |
| `animal_sound` | full | Phantom farm ambient |
| `ghost_light` | full | Temporary `LIGHT` block |
| `death_puff` | full | Player-scoped `POOF` |
| `grazed` | full | Grass → dirt |
| `bed` | full | Next bed click cancelled + action bar |
| `steps` | full | Echo footsteps after walk |
| `armor_float` | full | Lift stand; drop when near |
| `look_nudge` | degraded | See look_nudge below |
| `swallow_chat` | full | Next `AsyncChatEvent` cancelled |
| `guilt` | full | Red paper drop + settle |
| `fragile` | full | `PlayerItemDamageEvent` ×10 |
| `hidden_sky` | unsupported | Client sky render |
| `named_mob` | full | Distant named mob |
| `fake_command` | degraded | See fake_command below |
| `double_tab` | degraded | See double_tab below |
| `nameless` | degraded | See nameless below |
| `leaves_vanish` | full | Natural leaves vanish |
| `phantom_record` | full | Indoor jukebox disc 13 |
| `chest_lid` | full | Closed chest open sound only |
| `composter` | full | Composter fill sound |
| `campfire` | full | Unlit campfire restored if still unlit |
| `note_block` | full | Indoor note hit |
| `bell` | full | Bell ring without a strike |
| `lectern` | full | Next page, no rollback |
| `candle_dim` | full | Candle unlit, then relit |
| `shy_light` | full | Temporary `LIGHT` that vanishes on look or approach |
| `light_flicker` | full | 1–4 short `LIGHT` flashes |
| `hotbar_nudge` | full | Real hotbar swap |
| `empty_hand` | degraded | See empty_hand below |
| `stacked` | degraded | See stacked below |
| `villager_hmm` | full | Phantom villager ambient |
| `minecart` | full | Minecart sound at rails |
| `door_stuck` | full | Next wooden door closes after open |
| `map_fold` | degraded | See map_fold below |
| `tab_ping` | degraded | See tab_ping below |
| `bad_ping` | degraded | See bad_ping below |

Totals: **full 41** / **degraded 10** / **unsupported 2**.

## Tradeoffs

### `title` (unsupported)

1. The mod sends a client payload that changes the OS window title.
2. The plugin registers `title` and fails with `commands.silently.event.title.unsupported`.
3. There is no vanilla or Paper packet for the OS window title.
4. Operators see an explicit failure; players never get a title change on Paper-only clients.
5. Follow-up: only with a companion client mod or custom channel.

### `hidden_sky` (unsupported)

1. The mod sends a client cue and a mixin hides the sun/moon while under a roof.
2. The plugin fails with `commands.silently.event.hidden_sky.unsupported`.
3. Server `setDayTime` / `setFullTime` would change the day for everyone; sky drawing is client-only.
4. Ambient rolls skip this event's effect; forced `/silently event` reports unsupported.
5. Follow-up: companion client mod.

### `rename` (degraded)

1. The mod renames an item to `?` and restores on hold, cursor, or client hover packet.
2. The plugin renames and restores on hold/cursor only; there is no hover restore.
3. Paper has no public client hover packet equivalent without a custom channel.
4. Items still flip to `?` and recover when selected or carried; hovering another slot does not restore.
5. Follow-up: custom plugin channel + optional client mod.

### `look_nudge` (degraded)

1. The mod nudges client look for one tick without changing server yaw/pitch.
2. The plugin applies a real teleport look nudge and restores it on the next tick.
3. Server look packets always update the authoritative orientation.
4. The player feels a twitch; other plugins reading yaw/pitch see a one-tick change.
5. Follow-up: client cue channel for a pure visual nudge.

### `fake_command` (degraded)

1. The mod rewrites the next chat line to look like `/command` in the client's history, then answers unknown-command or runs a real parse path.
2. The plugin cancels the next chat and sends an unknown-command style reply; the client's arrow-up history is unchanged (no leading `/`).
3. Chat history is client-side; Paper cannot inject `/` into it.
4. The player still loses the message and sees a failure reply; the history trick is missing.
5. Follow-up: companion client mod for history rewrite.

### `double_tab` (degraded)

1. The mod injects a pure client-side duplicate tab entry for one second.
2. The plugin sends real player-info ADD/REMOVE packets (reflection on 26.3) for ~1 s.
3. Without a client mixin, any second row is a real list entry for that client.
4. Tab flickers a second name; it is not a zero-authority client fake.
5. Follow-up: client cue, or keep packet approach pinned to Paper builds.

### `nameless` (degraded)

1. The mod blanks the next chest/barrel title with a client screen mixin.
2. The plugin cancels open, clears the block custom name, and reopens the container so the title is empty.
3. That is a server-visible name change on the block, not a one-shot client overlay.
4. The next chest/barrel opens without a title; the block may briefly lose a custom name.
5. Follow-up: open-container packet with empty title without mutating block name permanently, if a stable Paper API appears.

### `empty_hand` (degraded)

1. The mod blanks the selected hotbar slot on the client for 1–2 ticks while the server stack stays put.
2. The plugin sends a fake `ClientboundContainerSetSlotPacket` and restores the real slot on the next ticks.
3. Without a companion client mod this is a real inventory packet, not a mixin overlay.
4. If the packet path is unavailable the event fails instead of pretending to work. The held item cannot be used as empty on the server.
5. Follow-up: keep the NMS slot constructor pinned to Paper builds.

### `stacked` (degraded)

1. The mod shows count 99 on non-empty slots for one tick; server stacks are unchanged.
2. The plugin sends fake slot packets with count 99, then restores the real counts.
3. Vanilla clients draw the sent count even above 64.
4. Using the extra items still hits the server stack, so 99 cannot be spent. If packets fail, the event fails.
5. Follow-up: same packet pin as `empty_hand`.

### `map_fold` (degraded)

1. The mod sends noisy map colors, then the real map packet after about a second.
2. The plugin sends a reflected map-data packet with noise, then `Player.sendMap`.
3. Map rendering is client-side; the server still holds the real colors.
4. The next held filled map flickers noise, then returns. If the noise packet cannot be built, the curse stays armed until packets work.
5. Follow-up: public Paper map packet API if one appears.

### `tab_ping` (degraded)

1. The mod sets one tab latency negative on the client so the list draws `?`.
2. The plugin sends a real player-info latency update to the target client, then restores the saved ping.
3. This is a list packet, not a zero-authority client fake.
4. One row shows unknown ping for about a second. If reflection fails, the event fails.
5. Follow-up: same player-info pin as `double_tab`.

### `bad_ping` (degraded)

1. The mod raises every listed player's latency to the one-bar threshold on the client.
2. The plugin sends real player-info latency updates for everyone, including the target, then restores saved pings.
3. Other plugins that read ping still see the real values; only that client's tab is rewritten.
4. For several seconds every row shows one bar. If reflection fails, the event fails.
5. Follow-up: same player-info pin as `double_tab`.

### Build / NMS

1. The NeoForge mod compiles against NeoForm on JDK 21 / Gradle 9.2.1.
2. `:paper` uses a JDK **25** toolchain and `paper-api:26.3.build.277-stable` only; no paperweight. `double_tab`, `tab_ping`, `bad_ping`, `empty_hand`, `stacked`, and `map_fold` use runtime reflection against Mojang-named classes.
3. paperweight-userdev would need a newer Gradle plugin API and would risk ModDevGradle on 9.2.1. Minecraft 26.3 is unobfuscated enough for limited reflection.
4. A Paper bump that renames player-info, slot, or map packet classes breaks those packet paths; other events stay on the public API.
5. Follow-up: compiled NMS source set when the root Gradle can load paperweight safely.
