# CleanStands

[![Minecraft Version](https://img.shields.io/badge/Minecraft-26.1.2%20%7C%2026.2-brightgreen?style=flat-square&logo=minecraft)](README.md)
[![Platform](https://img.shields.io/badge/Platform-Fabric-blue?style=flat-square&logo=fabric)](README.md)
[![Java Target](https://img.shields.io/badge/Java-25-orange?style=flat-square&logo=openjdk)](README.md)
[![Mod Version](https://img.shields.io/badge/Version-1.4.0-purple?style=flat-square)](README.md)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

Client-side Fabric mod that hides armor stands, their equipment and holograms, and optimizes item frames with hotkeys and an in-game settings GUI, for cleaner and faster crowded areas.

## Русский

### Что это

`CleanStands` (mod id `cleanstands`) — лёгкий клиентский Fabric-мод для Minecraft 26.1.2–26.2, очищающий экран от визуального мусора и поднимающий FPS на перегруженных спавнах, в торговых кварталах и лобби. Он скрывает стойки для брони с их экипировкой и текстовыми голограммами и оптимизирует рамки (Item Frames).

### Возможности

- **Полное скрытие стоек**: модели (тело, руки, голова, подставка), предметы в руках и надетая броня, именные теги и текстовые голограммы;
- **Режимы фильтрации**: все стойки (по умолчанию) либо только невидимые/маркерные (парящие голограммы и серверный текст) с сохранением декоративных манекенов;
- **Точная настройка**: независимые переключатели для моделей, предметов/брони и тегов; быстрые режимы стойки — видимая, полностью скрытая, только имена;
- **Оптимизация рамок**: скрытие деревянной/светящейся модели рамки с сохранением предмета или карты; полное отсечение дальних рамок до извлечения render state; настраиваемая дистанция полного рендера (16/24/32/48/64/96 блоков или без лимита) и бюджет ближайших рамок (64/96/128/192/256/384 или без лимита); пропуск пустых скрытых рамок и рамок, которые закрыты непрозрачной стеной со стороны камеры (рамки на стекле, на одиночной опоре и «висящие» фиксированные рамки остаются видимыми);
- **Оптимизация голограмм без изменения картинки** (опция «Оптимизировать голограммы», включена по умолчанию): текст голограммы (имени) стойки кэшируется и пересобирается только при смене имени или команды, поэтому ванильный кэш BiDi-раскладки перестаёт промахиваться каждый кадр; невидимые стойки без имени, экипировки и свечения не проходят подготовку к отрисовке; у стоек без экипировки пропускается проход слоёв;
- **Оптимизация текста табличек без изменения картинки** (вкладка «Таблички», опция включена по умолчанию): текст стороны таблички, повёрнутой от камеры (его всё равно закрывает доска), и пустые строки не отправляются на отрисовку; ванилла рисует обе стороны по 4 строки на каждую табличку каждый кадр. Дополнительно можно ограничить дальность отрисовки текста табличек (16/24/32/48 блоков; по умолчанию без ограничения, как в ванилле);
- **Обратная связь**: статус в actionbar (`[CleanStands] Armor Stands: HIDDEN` / `VISIBLE`) и звук при переключении;
- **0-лаг**: архитектура раннего отсечения полностью пропускает извлечение состояния сущностей и конвейер рендеринга, когда объекты скрыты.

### Управление

| Действие | Клавиша по умолчанию | Переназначение |
|---|---|---|
| Скрыть/показать стойки и голограммы | не назначена | Options → Controls → CleanStands |
| Переключить оптимизацию рамок | не назначена | Options → Controls → CleanStands |
| Открыть экран настроек CleanStands | не назначена | Options → Controls → CleanStands |

Все клавиши не назначены по умолчанию, чтобы не конфликтовать с другими модами — назначьте нужные в меню управления.

### Настройки

Современный экран настроек с встроенными HUD-панелями, 3D-рендером предмета на стойке и цветными бейджами статуса; открывается по клавише или через **Mod Menu**. Конфигурация сохраняется в `config/cleanstands.json` атомарно, с восстановлением из `.bak`.

### Установка

1. **Fabric Loader** `0.19.3+` и **Fabric API**.
2. Скопируйте `cleanstands-1.4.0.jar` из `build/libs/` в папку `mods/`.
3. **Mod Menu** — опционально, открывает экран настроек.

**Требования:** Minecraft `26.1.2`–`26.2` (один JAR) · Java `25` · только клиент.

### Сборка

```powershell
.\gradlew.bat clean build                            # 26.1.2 (по умолчанию) + тесты
.\gradlew.bat clean build "-Pminecraft_version=26.2" # проверка на 26.2
```

Готовый JAR: `build/libs/cleanstands-1.4.0.jar`.

---

## English

### What It Is

`CleanStands` (mod id `cleanstands`) is a lightweight client-side Fabric mod for Minecraft 26.1.2–26.2 that declutters the screen and lifts FPS in crowded spawns, shop districts, and lobbies. It hides armor stands with their equipment and text holograms, and optimizes item frames.

### Features

- **Full armor-stand hiding**: models (body, arms, head, base plate), held items and worn armor, name tags and text holograms;
- **Filter modes**: all armor stands (default) or only invisible/marker stands (floating holograms, server text) while keeping decorative mannequins;
- **Granular control**: independent toggles for models, held items/armor, and name tags; quick stand modes — visible, fully hidden, names only;
- **Item-frame optimization**: hides the wooden/glowing frame model while keeping its item or map; fully culls distant frames before render-state extraction; configurable full-render distance (16/24/32/48/64/96 blocks or Unlimited) and nearest-frame budget (64/96/128/192/256/384 or Unlimited); skips empty hidden frames and frames hidden behind an opaque wall from the camera's side (frames on glass, on a lone pillar, and floating fixed frames stay visible);
- **Hologram optimization with no visual change** ("Optimize Holograms", on by default): each stand's name-tag text is cached and rebuilt only when its name or team changes, so vanilla's BiDi layout cache stops missing every frame; invisible stands with no name, equipment, or glow skip render-state extraction entirely; stands with no equipment skip the layer pass;
- **Sign text optimization with no visual change** ("Signs" tab, on by default): text on the side of a sign facing away from the camera (hidden behind the board anyway) and blank lines are no longer submitted; vanilla submits both sides, 4 lines each, for every sign every frame. Optionally limit the sign text render distance (16/24/32/48 blocks; Unlimited by default, as in vanilla);
- **Feedback**: actionbar status (`[CleanStands] Armor Stands: HIDDEN` / `VISIBLE`) and a toggle sound;
- **0-lag**: an early-culling architecture skips entity state extraction and the render pipeline entirely when objects are hidden.

### Controls

| Action | Default key | Rebind |
|---|---|---|
| Toggle armor stands and holograms | unbound | Options → Controls → CleanStands |
| Toggle item-frame optimization | unbound | Options → Controls → CleanStands |
| Open CleanStands settings | unbound | Options → Controls → CleanStands |

All keys are unbound by default to avoid clashing with other mods — bind the ones you want in the Controls menu.

### Configuration

A modern settings screen with embedded HUD panels, 3D armor-stand item rendering, and colored status badges; opened via a keybind or **Mod Menu**. Configuration is saved to `config/cleanstands.json` atomically, with `.bak` recovery.

### Installation

1. **Fabric Loader** `0.19.3+` and **Fabric API**.
2. Copy `cleanstands-1.4.0.jar` from `build/libs/` into `mods/`.
3. **Mod Menu** — optional, opens the settings screen.

**Requirements:** Minecraft `26.1.2`–`26.2` (single JAR) · Java `25` · client-only.

### Building

```powershell
.\gradlew.bat clean build                            # 26.1.2 (default) + tests
.\gradlew.bat clean build "-Pminecraft_version=26.2" # verify against 26.2
```

Output JAR: `build/libs/cleanstands-1.4.0.jar`.

## Лицензия / License

[MIT](LICENSE). Developed by LTS_Server.
