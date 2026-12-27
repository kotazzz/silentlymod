# Silently

[Русский](README.ru.md)

Ambient events for Minecraft **1.21.1** on NeoForge. Small, unexplained things happen around the player: sounds, glances, doors, signs, inventory. The pool has **53** events.

| | |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.250 |
| Java | 21 |
| Mod id | `silently` |
| Version | 1.0.0 |
| License | All Rights Reserved |

## Build

```bat
gradlew.bat build
```

The jar is written to `build/libs/silently-1.0.0.jar`. Put it in the `mods` folder of a NeoForge 1.21.1 instance.

On Linux and macOS use `./gradlew build`.

## Run the dev client

JDK 21 is required. `gradlew.bat` looks for `C:\Program Files\Microsoft\jdk-21*`. `org.gradle.java.home` in `gradle.properties` points at a local JDK; change that path if yours is different.

```bat
gradlew.bat runClient
```

`run-client.bat` does the same thing. The task prepares `run/`:

- optimization mods are downloaded into `run/mods`
- the MCPied jar is copied from `../MCPied/build/libs` (build that sibling project first)
- the flat world `test` is copied from `dev/saves/test` if it is not already in `run/saves`

The client opens the world `test`. `/test` checks that the mod is loaded.

## Commands

Staff only: NeoForge permission level 2+, Paper `silently.admin` (default op). Default players do not see `/silently` in tab complete; it behaves like an unknown command. Feedback goes only to the operator, never to targets.

- `/silently event <players> <event>` — specific event on one or many (`@p`, `@a`, names)
- `/silently ambient <players>` — random ambient roll on one or many
- `/silently scheduler` — show active sessions
- `/silently events` — list events with enabled/weight/cooldown
- `/silently reload` — refresh config (Paper: full `config.yml`; NeoForge: phrases, use `/reload` for server.toml)

### Config and permissions

**NeoForge** writes `config/silently-server.toml` on first dedicated/server start: ambient cadence, per-event `enabled` / `weight` / `cooldown_seconds` (`-1` = built-in default), phrase lists, `ops_bypass`, `bypass_players`, GUI-hit chance.

**Paper** uses `plugins/Silently/config.yml` with the same knobs plus Bukkit permissions:

| Permission | Default | Meaning |
|---|---|---|
| `silently.admin` | op | Admin commands |
| `silently.bypass` | op | Immune to ambient rolls |
| `silently.ambient` | true | Can receive ambient events |
| `silently.ambient.<id>` | true | Can receive that event |

Disable an event for everyone with `events.<id>.enabled: false`, or deny a group `silently.ambient.hunger` via LuckPerms.

## Paper 26.3 plugin

Separate delivery path. It does not replace the NeoForge mod. Spigot-only servers are not a release target.

The `:paper` module compiles with **JDK 25**. The Gradle daemon stays on the JDK 21 path in `gradle.properties`. The Paper process also needs JDK 25.

```bat
gradlew.bat :paper:jar
```

Copy `paper/build/libs/silently-paper-1.0.0.jar` into the server `plugins/` folder and start **Paper 26.3** (tested on build **277**).

Local test tree: `run/paper-26.3/` (gitignored under `run/`). Example start:

```bat
"C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot\bin\java.exe" -Xms1G -Xmx2G -jar paper-26.3-277.jar --nogui
```

Use a free game port (this repo uses **25581** so it does not collide with other local Paper instances). `online-mode=false`, `spawn-protection=0`, `eula=true`.

Event parity, degraded behavior, and unsupported events (`title`, `hidden_sky`) are documented in [`paper/TRADEOFFS.md`](paper/TRADEOFFS.md). Planning notes: [`PAPER_PORT_BRIEF.md`](PAPER_PORT_BRIEF.md).

## License

All Rights Reserved.
