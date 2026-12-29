# Modern Workstations

A client-side Fabric mod for **Minecraft 26.4** that gives the workstation screens a clean, dark, modern look:
crafting table, furnace, blast furnace, smoker, anvil, smithing table, grindstone, stonecutter, loom,
cartography table, enchanting table and brewing stand, plus your inventory, the creative inventory, chests (single,
double, barrels, ender chests), shulker boxes, hoppers, dispensers, droppers, the crafter, the recipe book, the pause
menu, the main menu and Minecraft's settings menus (Options, Video, Sound, Controls, Key Binds...). Everything can be switched on/off and customised in the **Modern UI settings** (press **K**).

![Preview](docs/preview.png)

![More screens](docs/more-screens.png)

![Creative inventory](docs/creative.png)

![Menus and settings](docs/menus-and-settings.png)

![Settings menus](docs/settings-menus.png)

![Brewing guide](docs/brewing-guide.png)

- Drawn panels with soft shadows, rounded edges and an accent colour per workstation
- Inset slot wells, pulsing accent rims on result slots, and a separate inventory tray
- Animated hover highlight on slots (fades in and out, follows keyboard focus too)
- Smooth progress: furnace flame and arrow, brewing fuel, progress and bubbles are eased between server ticks, with a moving sheen
- **Potion recipe guide** beside the brewing stand (toggle with the book button on the stand):
  - **search bar**: find recipes by potion or ingredient name
  - **click a recipe** to move its bottles and ingredient from your inventory into the stand
  - follows what's in the stand: recipes for the bottles you put in, recipes using the ingredient you put in, or all potions
  - useful recipes come first; the many "Mundane"/"Thick" dead ends are listed last
  - close it with the × on the guide, reopen it with the book button on the stand
  - recipes you can brew right now (bottle and ingredient on hand) are highlighted and listed first
  - hover any icon for the full item tooltip; scroll with the mouse wheel; **+** marks longer-lasting and **II** stronger versions
  - singleplayer reads the world's real recipes (datapacks included); on servers it uses the game's built-in vanilla recipes, minus any the server doesn't allow
- **Pause menu and main menu**: a panel behind the buttons and modern buttons with a smooth accent glow
- **Settings menus**: Options, Video, Sound, Controls, Key Binds and the other option menus get the panel, modern buttons, sliders and scrollbar.
  With **Sodium** installed, the Video Settings menu is left alone (Sodium has its own)
- **Modern UI settings** (press **K**, rebindable under Controls > Key Binds, or click the gear in the corner of the pause/main menu):
  - **master switch** ("Modern UI: ON/OFF") turns the whole mod off for a pure vanilla look
  - turn each part on or off: workstations, chests & storage, inventory (survival + creative), recipe book, potion guide, pause menu, main menu, settings menus
  - theme (Slate, Midnight, Charcoal, Amethyst, Forest, Crimson), panel opacity, accent colour (per screen or one of 9 colours)
  - slot hover style (glow, outline, off), and each animation on or off
  - saved in `config/modern_workstations.json`
- Matching original sprites for stonecutter and loom buttons, scrollers, enchant rows and the anvil name field

Purely visual and client-side. It works on vanilla servers and doesn't change gameplay, recipes, menus or slot positions.

## Versions

| | |
|---|---|
| Minecraft | 26.4 (`~26.4`, so 26.4.x too) |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | Not required (0.169.4+26.4 is the matching version if you use it) |
| Mappings | None: Minecraft 26.x ships unobfuscated, so the code uses Mojang's own names |
| Java | 25 |

## Modrinth

- Loader: Fabric. Game versions: 26.4, 26.4.1
- Environment: client-side only (required on client, unsupported on server)
- Dependencies: none

## Install

1. Install Fabric Loader 0.20.1+ for Minecraft 26.4 using the installer from fabricmc.net.
2. Put `modern-workstations-1.4.0.jar` into your `.minecraft/mods` folder.
3. Start the game with the Fabric profile.

## Build

```
./gradlew build          # jar in build/libs/
```

`./gradlew runClientGameTest` launches the real client, opens every restyled screen on real blocks
and saves screenshots to `build/run/clientGameTest/screenshots/`.

All art is generated: panels are drawn in code (`ModernGui`, `Paint`) and the sprites come from
`tools/generate_sprites.py`. No textures from Minecraft or other mods are included. The mod's sprites live in its own namespace and are only swapped in for parts you have switched on, so resource packs and vanilla are untouched when a part is off.

## License

MIT
