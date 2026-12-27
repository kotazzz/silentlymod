# Silently

[English](README.md)

Эмбиент-события для Minecraft **1.21.1** на NeoForge. Вокруг игрока происходят мелкие необъяснимые вещи: звуки, взгляды, двери, таблички, инвентарь. В пуле **53** события.

| | |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.250 |
| Java | 21 |
| Id мода | `silently` |
| Версия | 1.0.0 |
| Лицензия | All Rights Reserved |

## Сборка

```bat
gradlew.bat build
```

Jar появится в `build/libs/silently-1.0.0.jar`. Его кладут в папку `mods` сборки NeoForge 1.21.1.

На Linux и macOS команда такая: `./gradlew build`.

## Запуск клиента для разработки

Нужен JDK 21. `gradlew.bat` ищет `C:\Program Files\Microsoft\jdk-21*`. В `gradle.properties` путь `org.gradle.java.home` указывает на локальный JDK — поменяйте его, если у вас другой.

```bat
gradlew.bat runClient
```

`run-client.bat` делает то же самое. Задача сама готовит `run/`:

- моды оптимизации скачиваются в `run/mods`
- jar соседнего проекта MCPied копируется из `../MCPied/build/libs` (сначала соберите тот проект)
- плоский мир `test` копируется из `dev/saves/test`, если его ещё нет в `run/saves`

Клиент сразу заходит в мир `test`. Команда `/test` проверяет, что мод загрузился.

## Команды

Только стафф: NeoForge уровень 2+, Paper `silently.admin` (по умолчанию op). У обычных игроков `/silently` не в табе и выглядит как неизвестная команда. Ответы команд только оператору, не целям.

- `/silently event <игроки> <событие>` — конкретное событие на одного или многих (`@p`, `@a`, ники)
- `/silently ambient <игроки>` — случайный эмбиент на одного или многих
- `/silently scheduler` — активные сессии
- `/silently events` — список: вкл/вес/кулдаун
- `/silently reload` — конфиг (Paper: весь YAML; NeoForge: фразы, полный toml через `/reload`)

### Конфиг и права

**NeoForge** создаёт `config/silently-server.toml`: частота эмбиента, на каждое событие `enabled` / `weight` / `cooldown_seconds` (`-1` = встроенный дефолт), списки фраз, `ops_bypass`, `bypass_players`, шанс GUI-hit.

**Paper** — `plugins/Silently/config.yml` с теми же рычагами и Bukkit-правами:

| Право | По умолчанию | Смысл |
|---|---|---|
| `silently.admin` | op | Админ-команды |
| `silently.bypass` | op | Не получает эмбиент-роллы |
| `silently.ambient` | true | Может получать эмбиент |
| `silently.ambient.<id>` | true | Может получать это событие |

Выключить событие всем: `events.<id>.enabled: false`. Забрать у группы одно событие: отнять `silently.ambient.hunger` в LuckPerms.

## Плагин Paper 26.3

Отдельный путь поставки. Не заменяет NeoForge-мод. Серверы только на Spigot не являются целью релиза.

Модуль `:paper` собирается на **JDK 25**. Демон Gradle остаётся на JDK 21 из `gradle.properties`. Процессу Paper тоже нужен JDK 25.

```bat
gradlew.bat :paper:jar
```

Скопируйте `paper/build/libs/silently-paper-1.0.0.jar` в `plugins/` и запустите **Paper 26.3** (проверено на build **277**).

Локальный тестовый каталог: `run/paper-26.3/` (уже под `run/` в `.gitignore`). Пример запуска:

```bat
"C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot\bin\java.exe" -Xms1G -Xmx2G -jar paper-26.3-277.jar --nogui
```

Игровой порт должен быть свободным (в этом репо — **25581**). `online-mode=false`, `spawn-protection=0`, `eula=true`.

Паритет событий, degraded и unsupported (`title`, `hidden_sky`) — в [`paper/TRADEOFFS.md`](paper/TRADEOFFS.md). Бриф порта: [`PAPER_PORT_BRIEF.md`](PAPER_PORT_BRIEF.md).

## Лицензия

All Rights Reserved.
