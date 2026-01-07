# Timo's Murim Mod

Fabric мод для Minecraft 1.21.1 — система культивации в стиле мурим-манхвы.

## Быстрый старт

```bash
./gradlew build          # Собрать мод
./gradlew runClient      # Запустить клиент
./gradlew runServer      # Запустить сервер
```

**Требуется Java 21!**

## Структура проекта

```
src/
├── main/java/com/timo/murim/     # Серверная логика
│   ├── TimosMurim.java           # Точка входа
│   ├── data/                     # Данные игрока (Qi, Stability, etc)
│   ├── technique/                # Система техник
│   ├── ritual/                   # Ритуалы (даньтянь, прорыв)
│   ├── block/                    # Блоки (Inscription Table, Dummy)
│   └── item/                     # Предметы (свитки, мануалы, пилюли)
├── client/java/com/timo/murim/client/  # Клиентская логика
│   ├── TimosMurimClient.java     # Клиентская точка входа
│   ├── render/                   # VFX, HUD
│   ├── keybind/                  # Клавиши (R, N)
│   └── screen/                   # GUI (Journal, Inscription Table)
└── main/resources/
    ├── fabric.mod.json
    ├── assets/timosmurim/
    │   ├── textures/
    │   ├── models/
    │   └── lang/
    └── data/timosmurim/
        └── techniques/           # JSON техник
```

## Архитектура

### Composition вместо Inheritance

```java
// НЕ делать:
class PlumBlossomSlash extends SwordTechnique

// Делать:
Technique technique = new Technique.Builder("plum_blossom")
    .cost(new QiCost(35))
    .cooldown(20)
    .addState(new WindupState(0.8f))
    .addState(new StrikeState(0.25f))
    .vfx(new VfxComponent("plum_hexagon"))
    .build();
```

### Data-Driven техники

Техники загружаются из JSON:
- `data/timosmurim/techniques/*.json`

### State Machine

Продвинутые техники используют FSM:
```
Idle → Windup → Strike → Aftermath → Cooldown
```

## MVP Фичи

См. полный дизайн-док: `../docs/2026-01-07-murim-mod-mvp.md`

1. Данные игрока (Qi, Stability, Body, Insight)
2. Стол Писаний + медитация
3. Ритуал даньтяня ("точка природы")
4. Хотбар техник + loadout
5. 5 техник (Rising Slash, Down Slash, Death Step, Iron Palm, Plum Blossom)
6. Мастерство (Novice → Adept → Master)

## Команды

- `R` — переключить хотбар техник
- `N` — открыть Technique Journal

## Зависимости

- Fabric Loader 0.16.9+
- Fabric API 0.110.5+
- Minecraft 1.21.1

## Тестирование

**ВАЖНО: После каждого этапа разработки — пиши тесты и тестируй сам!**

### Процесс разработки

1. Написать код фичи
2. Написать unit тесты
3. Запустить `./gradlew test`
4. Если нужно — написать Game Test
5. Запустить `./gradlew runGameTest`
6. Убедиться что всё работает
7. Только потом коммит

### Типы тестов

```bash
./gradlew test           # Unit тесты (JUnit 5)
./gradlew runGameTest    # In-game тесты (Game Test Framework)
```

### Что тестировать

| Этап | Тесты |
|------|-------|
| Данные игрока | Формулы Qi/Stability/Body/Insight |
| JSON техники | Парсинг, валидация |
| State Machine | Переходы состояний |
| Components | Каждый компонент отдельно |
| Техники | Урон, cooldown, cost |
| Ритуалы | Progress/Noise логика |

### Debug команды (для ручного тестирования)

```
/murim debug qi <amount>           # Установить Qi
/murim debug stability <amount>    # Установить Stability
/murim debug realm <name>          # Установить реалм
/murim debug technique <id>        # Тест техники
/murim debug ritual start          # Начать ритуал
```

### Структура тестов

```
src/test/java/com/timo/murim/
├── data/
│   ├── QiSystemTest.java
│   ├── StabilityTest.java
│   └── MasteryTest.java
├── technique/
│   ├── TechniqueLoaderTest.java
│   ├── StateMachineTest.java
│   └── ComponentTest.java
└── ritual/
    └── DantianRitualTest.java
```

## Git

Репозиторий содержит **только мод**.
Документация хранится в `CodeProjects/docs/`.
