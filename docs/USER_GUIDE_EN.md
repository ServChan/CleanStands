# CleanStands — User Guide

Mod version: 1.5.1 · Minecraft 26.3 · Fabric · client-only

[Русская версия](USER_GUIDE_RU.md)

## Contents

1. [What the mod does](#what-the-mod-does)
2. [Installation](#installation)
3. [Getting started](#getting-started)
4. [Presets](#presets)
5. [Optimizations with no quality loss](#optimizations-with-no-quality-loss)
6. [Simplifying and hiding](#simplifying-and-hiding)
7. [Hotkeys](#hotkeys)
8. [All settings by tab](#all-settings-by-tab)
9. [Statistics](#statistics)
10. [Compatibility](#compatibility)
11. [Files](#files)
12. [FAQ](#faq)
13. [Building from source](#building-from-source)

## What the mod does

Server spawns, markets and lobbies hold hundreds of item frames, signs and armor stands with holograms. The vanilla game prepares all of them for rendering, even those behind walls, and FPS drops. CleanStands does two things:

1. **Renders faster without changing the picture**: it skips what you cannot see and does not repeat work that is already done. This is on by default and changes nothing on screen.
2. **Optionally removes visual clutter**: it hides armor stands and their holograms, the wooden frame models, and limits frame and sign text distance.

The mod runs only on your side. The server does not need it, and other players see everything as usual.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) `0.19.3` or newer for Minecraft 26.3.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 26.3 into the `mods` folder.
3. Put `cleanstands-1.5.1.jar` into `mods` (see [Building from source](#building-from-source)).
4. Optional: [Mod Menu](https://modrinth.com/mod/modmenu) to open the settings from the mod list.

Java 25 is required.

## Getting started

Right after installation the mod runs with the **Clean** preset: lossless optimizations are on, and armor stands (with their labels) and wooden frame models are hidden. Items and maps in frames stay visible.

If you want everything to look like the normal game and just run faster, open the settings and pick the **Vanilla look** preset.

To open the settings:

- through Mod Menu: **Mods → CleanStands → settings icon**;
- or bind Open CleanStands Settings in **Options → Controls → CleanStands**.

Changes show in the world immediately, before you save. **Done** and `Esc` save, **Cancel** restores the settings you had when the screen opened, **Defaults** restores the factory values.

## Presets

| Preset | What is on |
|---|---|
| **Vanilla look** | only the optimizations with no quality loss. The picture matches vanilla |
| **Clean** (default) | the same, plus armor stands and wooden frame models are hidden. No distance limits |
| **Max FPS** | like Clean, plus frames beyond 32 blocks or past the nearest 128, and sign text beyond 24 blocks, are not drawn |
| **Custom** | appears on its own when you change something by hand |

## Optimizations with no quality loss

All of these are on by default and do not change the picture.

**Item frames**

- **Skip frames behind walls.** Minecraft 26.3 culls frames only by the view frustum. The mod uses the same section visibility graph the game uses to skip blocks and chests, and does not prepare frames in sections the camera cannot see.
- **Skip frames behind their support.** A frame on an opaque block does not need to be prepared while you look at that block from the other side.
- **Skip hidden faces.** Faces of items and models pointing away from the camera are not sent to the GPU, which would discard them anyway. This covers items held by stands too. On a wall of framed blocks about half the faces are skipped.
- **Remember item models.** The model of an item in a frame is rebuilt only when the item changes, not every frame. Animated items (clocks, compasses) are not remembered.

**Signs**

- **Skip signs off screen.** The game checks visibility in 16×16×16 chunks of the world. The mod culls each sign past the edge of the screen on its own.
- **Skip hidden text.** Text on the side of a sign facing away from the camera, and blank lines, are not sent for rendering.
- **Remember text layout.** Line widths and glyph positions on signs and holograms are worked out once, not every frame, glowing outlined text included.

**Armor stands**

- **Skip stands behind walls.** Stands in hidden sections are skipped. Their labels stay visible through walls, as in vanilla.
- **Fast holograms.** When only a stand's label is visible, its pose, armor and items are not computed.
- **Lighten holograms.** Label text is kept ready, and invisible stands with no name or items are not prepared for rendering.

## Simplifying and hiding

These settings change the picture; turn them on as you like.

**Item frames** (the Simplify item frames switch, which the hotkey toggles):

- **Hide the frame itself**: the wooden model is not drawn, the item or map stays;
- **Skip empty hidden frames**: an empty frame without its model draws nothing anyway;
- **Frame distance**: unlimited, 16, 24, 32, 48, 64 or 96 blocks;
- **Frame limit**: unlimited, 64, 96, 128, 192, 256 or 384 nearest frames.

**Signs**:

- **Sign text distance**: unlimited, 16, 24, 32 or 48 blocks. The signs stay; only the text disappears.

**Armor stands**, the Armor stands mode:

| Mode | What you see |
|---|---|
| Visible | everything as in vanilla |
| Hidden (default) | stands and their labels are not drawn |
| Names only | stands are hidden, floating labels (holograms) stay |
| Custom | appears when you change the switches below by hand |

The mode switches are Hide stand models, Hide held items and armor, and Hide names and holograms. The Applies to setting is All stands or Markers and invisible; the second keeps ordinary decorative mannequins visible and hides only the utility stands servers use for holograms.

## Hotkeys

| Action | Default |
|---|---|
| Toggle Armor Stand Hiding | unbound |
| Toggle Item Frame Simplification | unbound |
| Open CleanStands Settings | unbound |

The keys are unbound so they do not clash with other mods. Bind them in **Options → Controls → CleanStands**.

After a key press an action bar message tells you what changed and a click plays. Both can be turned off with Action bar messages and Sound on toggle on the Overview tab.

## All settings by tab

### Overview

| Setting | Default | What it does |
|---|---|---|
| CleanStands optimizations | on | the main switch. Turn it off to compare with vanilla rendering |
| Preset | Clean | pick a ready-made preset |
| Action bar messages | on | a message after a hotkey press |
| Sound on toggle | on | a click after a hotkey press |

### Item Frames

| Setting | Default |
|---|---|
| Skip frames behind walls | on |
| Skip frames behind their support | on |
| Skip hidden faces | on |
| Remember item models | on |
| Simplify item frames | on |
| Hide the frame itself | on |
| Skip empty hidden frames | on |
| Frame distance | unlimited |
| Frame limit | unlimited |

### Signs

| Setting | Default |
|---|---|
| Skip signs off screen | on |
| Skip hidden text | on |
| Remember text layout | on |
| Sign text distance | unlimited |

### Armor Stands

| Setting | Default |
|---|---|
| Armor stands | Hidden |
| Skip stands behind walls | on |
| Fast holograms | on |
| Lighten holograms | on |
| Remember text layout | on (shared with signs) |
| Hide stand models | on |
| Hide held items and armor | on |
| Hide names and holograms | on |
| Applies to | All stands |

## Statistics

The Overview tab shows live statistics for the current frame when the screen is opened in a world:

- how many frames are drawn and how many are skipped behind walls;
- what share of item faces is skipped;
- how many item models and text layouts are reused;
- how many signs are skipped off screen;
- how many stands are drawn, how many show only a label and how many are skipped behind walls.

That shows what exactly the mod saves in a particular place.

## Compatibility

- **Sodium** has its own visibility culling, so Skip frames and stands behind walls do not run with it (Sodium does that itself). The other optimizations work.
- **Iris and shader packs**: face culling is off in the Iris shadow pass so shadows do not disappear.
- **Server holograms**: servers often make the labels above spawns and shops out of armor stands. In Hidden mode they disappear; pick Names only, or set Applies to Markers and invisible.

## Files

- `config/cleanstands.json` holds the settings. It is written atomically with a backup `cleanstands.json.bak`. If the file is damaged, the mod renames it to `cleanstands.json.corrupt` and loads the backup or the defaults.

## FAQ

**Holograms and labels disappeared on a server.** The default Clean preset hides stands together with their labels. Pick the Names only stand mode or the Vanilla look preset.

**Wooden frames disappeared, only the items are visible.** That is Hide the frame itself in the Clean preset. Turn it off or pick Vanilla look.

**FPS did not go up.** The mod helps where there are many frames, signs and stands. Check the statistics on the Overview tab: if little is skipped, the bottleneck is elsewhere. Try the Max FPS preset.

**An item in a frame does not update.** The model is remembered until the item changes (for at most a second) and is reset when resources reload. If you still see a stale look, turn off Remember item models and describe the case in [Issues](https://github.com/ServChan/CleanStands/issues).

**Does the server need the mod?** No, only you do.

## Building from source

JDK 25 is required.

```powershell
git clone https://github.com/ServChan/CleanStands.git
cd CleanStands
.\gradlew.bat build
```

On Linux and macOS use `./gradlew`. The jar is `build/libs/cleanstands-1.5.1.jar`.
