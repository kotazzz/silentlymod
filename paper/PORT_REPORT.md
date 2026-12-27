# Silently → Paper 26.3 — final report

## Architecture

- NeoForge mod under `src/` unchanged (JDK 21, Gradle 9.2.1).
- New subproject `:paper` (`paper/`), JDK **25** toolchain, `compileOnly paper-api:26.3.build.277-stable`.
- No paperweight; limited NMS reflection for `double_tab`, tab latency, fake slots, map noise, and the headless E2E player.
- Plugin: `dev.silently.paper.SilentlyPaperPlugin`, `paper-plugin.yml` `api-version: '26.3'`, `folia-supported: false`.
- Mirror of mod flow: `AmbientEvents` → `TriggerResult` / `ActiveSession` → `SessionTracker` + `CurseQueue` + `AmbientDirector`.
- Commands: `/silently event|ambient|scheduler|events` via `LifecycleEvents.COMMANDS`.
- Lang: Adventure `GlobalTranslator` + `assets/silently/lang/{en_us,ru_ru}.json`.

```text
gradlew.bat :paper:jar
→ paper/build/libs/silently-paper-1.0.0.jar
```

## Matrix

See [EVENT_MATRIX.md](EVENT_MATRIX.md) and [TRADEOFFS.md](TRADEOFFS.md).

| Status | Count | Events |
| --- | ---: | --- |
| full | 41 | all server-side ambient effects except the rows below |
| degraded | 10 | `rename`, `look_nudge`, `fake_command`, `double_tab`, `nameless`, `empty_hand`, `stacked`, `map_fold`, `tab_ping`, `bad_ping` |
| unsupported | 2 | `title`, `hidden_sky` |

## Raise the test server

1. JDK 25: `C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot\bin\java.exe`
2. Tree: `run/paper-26.3/` (Paperclip jar build **277**, `eula=true`, port **25581**, RCON **25582** / `silently-e2e`)
3. Plugin jar in `plugins/`; optional `plugins/Silently/config.yml` → `e2e-player: SilentlyBot` for headless tests
4. Start from that cwd with `--nogui`
5. Do not use this tree to restart production servers

## E2E

Checklist: [E2E_CHECKLIST.md](E2E_CHECKLIST.md). Runner: `tools/paper_e2e_checklist.py`.

Last automated pass on headless `SilentlyBot` (27.12.2026): **53/53**, **fail=0**, **skip=0**. `title` and `hidden_sky` returned the explicit unsupported message. Scene setup places the props for the 18 later events; leftover furnace/jukebox/campfire/candle/lectern sessions are cleared through air before a re-run. Server log lines: `Silently event <id> for SilentlyBot`.

## Tradeoffs / risks

- Documented 5-point tradeoffs for every degraded/unsupported event in TRADEOFFS.md.
- Paper or Minecraft bumps can break `TabListReflection` / `NmsE2e` method names; public-API events are safer.
- Keep Gradle 9.2.1 for NeoForge; do not upgrade wrapper “for paperweight” without a separate plan.
- Spigot-only is out of scope.
- Leave `e2e-player` empty on production.
