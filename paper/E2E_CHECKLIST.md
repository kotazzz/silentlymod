# Paper 26.3 E2E checklist

Server: `run/paper-26.3/`, Paper **26.3 build 277**, plugin `silently-paper-1.0.0`, JDK 25, port **25581**, RCON **25582**. Headless player: `SilentlyBot` (`e2e-player` in plugin config). Runner: `python tools/paper_e2e_checklist.py --player SilentlyBot`.

Live pass on 27.12.2026: **53** events, **fail=0**, **skip=0**. Command triggers wrote `Silently event <id> for SilentlyBot` to the server log; `title` and `hidden_sky` logged `failed`.

| Event | Expected | Result | Note |
| --- | --- | --- | --- |
| sign | full | pass | Sign at 2 64 0 |
| stare | full | pass | Nearby pig/nautilus |
| inventory | full | pass | Cobblestone slot move |
| rename | degraded | pass | Name → `?` (no hover restore) |
| furnace | full | pass | Lit at -2 64 0 |
| torch | full | pass | Redstone swap |
| hit | full | pass | Knockback + sound |
| title | unsupported | unsupported | Explicit failure message |
| frame | full | pass | Item frame rotated |
| break_sound | full | pass | Offset sound |
| door_sound | full | pass | Sound only |
| door | full | pass | Toggled |
| switch_sound | full | pass | Lever/button sound |
| armor_look | full | pass | Stand yaw session |
| hunger | full | pass | Drain session |
| silent_hurt | full | pass | Health −2 |
| look_up | full | pass | Mob pitch −90 |
| animal_sound | full | pass | Offset ambient |
| ghost_light | full | pass | LIGHT block placed |
| death_puff | full | pass | POOF particles |
| grazed | full | pass | Grass → dirt |
| bed | full | pass | Curse armed |
| steps | full | pass | Curse armed |
| armor_float | full | pass | Stand lifted |
| look_nudge | degraded | pass | Real look twitch |
| swallow_chat | full | pass | Curse armed |
| guilt | full | pass | Curse armed |
| fragile | full | pass | Curse armed |
| hidden_sky | unsupported | unsupported | Explicit failure message |
| named_mob | full | pass | Distant name |
| fake_command | degraded | pass | Curse armed |
| double_tab | degraded | pass | Player-info packets (reflection) |
| nameless | degraded | pass | Curse armed |
| leaves_vanish | full | pass | After `fill` oak_leaves non-persistent |
| phantom_record | full | pass | Indoor jukebox disc 13 |
| chest_lid | full | pass | Closed chest sound |
| composter | full | pass | Composter fill sound |
| campfire | full | pass | Unattended lit campfire |
| note_block | full | pass | Indoor note block |
| bell | full | pass | Bell ring |
| lectern | full | pass | Lectern with a next page |
| candle_dim | full | pass | Lit candle |
| shy_light | full | pass | Night or dark air |
| light_flicker | full | pass | LIGHT flashes |
| hotbar_nudge | full | pass | Hotbar swap |
| empty_hand | degraded | pass | Fake selected slot |
| stacked | degraded | pass | Fake count 99 |
| villager_hmm | full | pass | Hum without a nearby villager |
| minecart | full | pass | Rails nearby |
| door_stuck | full | pass | Curse armed |
| map_fold | degraded | pass | Curse armed |
| tab_ping | degraded | pass | Player-info latency |
| bad_ping | degraded | pass | Player-info latency |

Summary: **53/53** covered with **0 fail**. Unsupported = 2; degraded = 10. Re-runs replace leftover furnace, jukebox, campfire, candle, torch, and lectern through air so session-locked props can fire again. `leaves_vanish` needs a `fill` of non-persistent oak leaves; item frames need `Facing:0b` and an item.
