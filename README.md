# CleanStands

**CleanStands** is a lightweight, client-side Fabric mod for Minecraft 26.1.2–26.2 designed to completely disable the rendering of armor stands, held items in their hands, worn armor, and name tags/holograms.

Created to provide maximum visual cleanliness and performance in crowded server lobbies, shop districts, and multiplayer areas cluttered with floating text and armor stand decorations.

---

## Features

- **Master Hotkey Toggle (`H`)**: Instantly toggle armor stand rendering on or off during gameplay.
- **Full Visual Hiding**:
  - Hides armor stand models (body, arms, head, base plate).
  - Hides items held in armor stand hands and armor worn.
  - Hides name tags and floating text holograms created via armor stands.
- **Target Filtering Modes**:
  - **All Armor Stands** (Default): Completely hides every armor stand in the world.
  - **Markers / Invisible Only**: Targets only invisible/marker armor stands (floating holograms/server text) while keeping decorative visible mannequins.
- **Granular Customization**:
  - Independent toggles for models, held items/armor, and name tags.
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
| `H` | Toggle Armor Stand Hiding | Yes (Options -> Controls -> Key Binds -> CleanStands) |
| `Unbound` | Open CleanStands Settings GUI | Yes (Options -> Controls -> Key Binds -> CleanStands) |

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

Distributable JAR will be located in `build/libs/cleanstands-1.0.0.jar`.

---

## License

This project is licensed under the [MIT License](LICENSE).
