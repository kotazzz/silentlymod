# Silently Paper event matrix

Target: Paper 26.3 (pin build in TRADEOFFS). Status: `full` / `degraded` / `unsupported`.

| Event | Status | Paper approach |
|---|---|---|
| `sign` | full | Sign side lines / `Sign` API; replace one char with `?` |
| `stare` | full | Nearby LivingEntity mobs; session forces look-at via teleport/look |
| `inventory` | full | `PlayerInventory` slot swap (slots 9–35 source); `updateInventory` |
| `rename` | degraded | PDC mark + display name `?`; restore on hold/cursor only (no hover packet) |
| `furnace` | full | Set furnace `LIT`; session clears when inventory closed / fuel starts |
| `torch` | full | Torch → redstone torch; session restores after look / break |
| `hit` | full | Velocity knockback + hurt sound + damage indicator packets if available |
| `title` | unsupported | OS window title needs client channel; outside vanilla protocol |
| `frame` | full | `ItemFrame` rotation ±1 |
| `break_sound` | full | `playSound` break sounds at offset |
| `door_sound` | full | Wooden door/trapdoor sound without toggle |
| `door` | full | Toggle `Openable` wooden door/trapdoor |
| `switch_sound` | full | Button/lever click sound without toggle |
| `armor_look` | full | ArmorStand yaw toward player for N seconds |
| `hunger` | full | Drain food level −1 at 0/20/40 ticks |
| `silent_hurt` | full | `setHealth(health-2)` when hungry and safe |
| `look_up` | full | Freeze mob AI; set pitch −90 each tick |
| `animal_sound` | full | Ambient animal sound at offset |
| `ghost_light` | full | Place `LIGHT` block off-look; session removes |
| `death_puff` | full | Player-scoped `POOF` particles along look |
| `grazed` | full | Short/tall grass break + grass → dirt |
| `bed` | full | Curse: cancel next bed click + action bar |
| `steps` | full | Curse: after walk, echo step sounds |
| `armor_float` | full | Lift stand, no gravity; drop when near |
| `look_nudge` | degraded | Real teleport look nudge + revert (not one-tick client fake) |
| `swallow_chat` | full | Curse: cancel next `AsyncChatEvent` |
| `guilt` | full | Next kill drops red named paper; PDC; toss cancel; settle |
| `fragile` | full | Curse: `PlayerItemDamageEvent` ×10 for limited uses |
| `hidden_sky` | unsupported | Client sky mixin; `setDayTime` would affect all |
| `named_mob` | full | Distant mob custom name; clear near / timeout |
| `fake_command` | degraded | Cancel chat + unknown-command reply; no client `/` history |
| `double_tab` | degraded | Temporary real player-list entry (not pure client fake) |
| `nameless` | degraded | Next chest/barrel open with empty title via Paper inventory API |
| `leaves_vanish` | full | Natural leaves BFS vanish |
| `phantom_record` | full | Indoor idle jukebox plays disc 13; session clears without drop |
| `chest_lid` | full | Closed chest/trapped chest open sound; lid stays shut |
| `composter` | full | Nearest composter fill sound |
| `campfire` | full | Unlit if nobody is nearby; relight after a few seconds if unchanged |
| `note_block` | full | Indoor note block one hit |
| `bell` | full | Bell ring sound without striking |
| `lectern` | full | Page +1 on a lectern that has a next page |
| `candle_dim` | full | Lit candle unlit, restored after a short timer |
| `shy_light` | full | `LIGHT` in dark/night; removed on look, approach, or timeout |
| `light_flicker` | full | 1–4 short `LIGHT` flashes at new spots |
| `hotbar_nudge` | full | Real swap of a filled hotbar slot with a neighbor |
| `empty_hand` | degraded | Fake empty selected slot packet, then restore |
| `stacked` | degraded | Fake count 99 packets, then restore |
| `villager_hmm` | full | Villager ambient at an offset if none nearby |
| `minecart` | full | Minecart riding sound at nearest rails |
| `door_stuck` | full | Curse: next wooden door closes on the following tick |
| `map_fold` | degraded | Noise map packet, then `Player.sendMap` |
| `tab_ping` | degraded | Player-info latency `< 0` for about 1 s |
| `bad_ping` | degraded | Player-info latency raised to one bar, then restored |

Totals: **full 41** / **degraded 10** / **unsupported 2** (53).
