# Лабораторна робота: Gradle та Java Collections Framework

## Опис проєкту

Java-проєкт, зібраний за допомогою **Gradle** (Kotlin DSL) із **Version Catalog**
(`gradle/libs.versions.toml`). Реалізовано клас `ActionHistoryManager` — менеджер історії
дій з обмеженою ємністю на основі `java.util.Deque` (`ArrayDeque`). Використовується лише
стандартний `java.util.*`, сторонніх бібліотек для колекцій немає.

Пакет: `ua.kpi.comsys.collections`.

| Метод | Поведінка |
|---|---|
| `ActionHistoryManager(int maxCapacity)` | `maxCapacity <= 0` → `IllegalArgumentException` |
| `performAction(String)` | додає дію на початок; `null`/blank → `IllegalArgumentException`; при перевищенні ємності видаляється найстарша |
| `undo()` | видаляє й повертає найновішу дію (LIFO), `null` для порожньої історії |
| `peekRecentAction()` | повертає найновішу дію без видалення, `null` для порожньої історії |
| `getHistory()` | копія історії від найновішої до найстарішої; зміни копії не впливають на об'єкт |
| `getHistorySize()` | поточна кількість дій |
| `clear()` | очищає історію |

## Розрахунок варіанта

`V = N mod 3`, де N — номер залікової книжки (за відсутності — номер у списку групи).

N = 4, тому V = 4 mod 3 = **1** — «Менеджер історії дій з обмеженням ємності».

## Вимоги

- JDK 17+
- Gradle не потрібно встановлювати окремо: використовується Gradle Wrapper (`gradlew`)

## Збірка та запуск тестів

```bash
./gradlew build   # збірка + тести
./gradlew test    # лише тести
```

На Windows: `gradlew.bat build`, `gradlew.bat test`.

Звіт про покриття (JaCoCo): `build/reports/jacoco/test/html/index.html`.

## Структура

```
build.gradle.kts
settings.gradle.kts
gradle/libs.versions.toml                 # Version Catalog (JUnit 5)
src/main/java/ua/kpi/comsys/collections   # ActionHistoryManager
src/test/java/ua/kpi/comsys/collections   # JUnit 5 тести
```
