# Silently

[Русский](README.ru.md)

Ambient events for Minecraft **1.21.1** on NeoForge. Small, unexplained things happen around the player: sounds, glances, doors, signs, inventory.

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

These need permission level 2:

- `/silently event <player> <event>` — run one ambient event
- `/silently ambient <player>` — roll the ambient scheduler for a player
- `/silently scheduler` — show active sessions

## License

All Rights Reserved.
