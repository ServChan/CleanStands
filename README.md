# CleanStands

**CleanStands** is a lightweight, client-side Fabric mod for Minecraft 26.1.2–26.2 that optimizes crowded armor-stand and item-frame areas.

Created to provide maximum visual cleanliness and performance in crowded server lobbies, shop districts, and multiplayer areas cluttered with floating text and armor stand decorations.

---

## Features

- **Configurable Armor-Stand Hotkey (unbound by default)**: Instantly toggle armor stands and their holograms. Bind it under Options -> Controls -> Key Binds -> CleanStands.
- **Separate Item-Frame Hotkey (unbound by default)**: Toggle item-frame optimizations without changing armor-stand settings.
- **Full Visual Hiding**:
  - Hides armor stand models (body, arms, head, base plate).
  - Hides items held in armor stand hands and armor worn.
  - Hides name tags and floating text holograms created via armor stands.
- **Target Filtering Modes**:
  - **All Armor Stands** (Default): Completely hides every armor stand in the world.
  - **Markers / Invisible Only**: Targets only invisible/marker armor stands (floating holograms/server text) while keeping decorative visible mannequins.
- **Granular Customization**:
  - Independent toggles for models, held items/armor, and name tags.
  - Quick armor-stand modes: visible, fully hidden, or names only.
- **Item Frame Optimization**:
  - Hides the wooden/glowing frame model while keeping its item or map visible and interactive.
  - Fully culls distant item frames before render-state extraction for a larger performance gain.
  - Configurable full-render distances: 16, 24, 32, 48, 64, 96 blocks, or Unlimited.
  - Configurable nearest-frame budget: 64, 96, 128, 192, 256, 384, or Unlimited.
  - Skips empty frames whose models are hidden and frames viewed from behind.
- **Visual & Audio Feedback**:
  - Clean actionbar status notifications (`[CleanStands] Armor Stands: HIDDEN` / `VISIBLE`).
  - Subtle sound feedback when toggling via hotkey.
- **In-Game Settings GUI & Mod Menu Integration**:
  - Modern configuration GUI with embedded HUD panels, 3D armor stand item rendering, and colored status badges.
- **0-Lag Performance**:
  - Early-culling architecture skips entity state extraction and rendering pipelines completely when hidden.

---

## Controls

| Key | Action | Configurable |
|---|---|---|
| `Unbound` | Toggle armor stands and holograms | Yes (Options -> Controls -> Key Binds -> CleanStands) |
| `Unbound` | Toggle item-frame optimizations | Yes (Options -> Controls -> Key Binds -> CleanStands) |
| `Unbound` | Open CleanStands Settings GUI | Yes (Options -> Controls -> Key Binds -> CleanStands) |

All keys are unbound by default to avoid clashing with other mods; bind the ones you want in the Controls menu.

---

## Configuration & Persistence

Configuration is automatically saved to:
```text
.minecraft/config/cleanstands.json
```

Atomic writes with automatic `.bak` backup recovery ensure settings are never corrupted.

---

## Supported Versions & Requirements

- **Minecraft**: `26.1.2` – `26.2` (Single unified JAR)
- **Fabric Loader**: `0.19.3+`
- **Java**: `25`
- **Environment**: Client-side only (no server installation needed)

---

## Building from Source

```powershell
# Build for default target (26.1.2)
.\gradlew.bat clean build

# Verify build against Minecraft 26.2
.\gradlew.bat clean build -Pminecraft_version=26.2
```

Distributable JAR will be located in `build/libs/cleanstands-1.3.0.jar`.

---

## License

This project is licensed under the [MIT License](LICENSE).
