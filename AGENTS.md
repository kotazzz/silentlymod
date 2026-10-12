# Silently

NeoForge 1.21.1 мод. Пакет `dev.silently`. Эмбиент-события.

## JDK

Не задавай `JAVA_HOME` в каждой команде. Wrapper ищет `C:\Program Files\Microsoft\jdk-21*`, а Gradle читает `org.gradle.java.home` из `gradle.properties`.

## Локализация

Любой новый текст, который видит игрок, сразу добавляй в оба файла:

- `src/main/resources/assets/silently/lang/en_us.json`
- `src/main/resources/assets/silently/lang/ru_ru.json`

В коде для игрока используй только `Component.translatable(...)`. Не пиши `Component.literal(...)` для названий, описаний, GUI, подсказок и сообщений чата.

Ключи держи стабильными и иерархичными, например:

- `commands.silently.<command>.<entry>`
- `screen.silently.<screen>.<entry>`

## Тестовая сборка

`.\gradlew.bat runClient` сам готовит `run/`:

- моды оптимизации скачиваются в `run/mods`
- jar соседнего MCPied копируется из `../MCPied/build/libs` (сначала собери MCPied: `gradlew.bat build`)
- плоский мир `test` копируется из `dev/saves/test`, если в `run/saves` его ещё нет

Koshop в эту сборку не входит. Клиент сразу заходит в мир `test`. Проверка мода: команда `/test`.
