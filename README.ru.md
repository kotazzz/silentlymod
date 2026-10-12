# Silently

[English](README.md)

Эмбиент-события для Minecraft **1.21.1** на NeoForge. Вокруг игрока происходят мелкие необъяснимые вещи: звуки, взгляды, двери, таблички, инвентарь.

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

Нужен уровень прав 2:

- `/silently event <игрок> <событие>` — запустить одно эмбиент-событие
- `/silently ambient <игрок>` — прокрутить планировщик для игрока
- `/silently scheduler` — показать активные сессии

## Лицензия

All Rights Reserved.
