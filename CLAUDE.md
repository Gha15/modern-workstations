# Notes for Claude

## Commits

- Author every commit as the repository owner, with Claude as co-author, so GitHub shows both:
  - `git config user.name "Gha15"`
  - `git config user.email "276012861+Gha15@users.noreply.github.com"` (GitHub's noreply address for Gha15, keeps the personal email private)
  - End the commit message with the `Co-Authored-By: Claude ...` trailer.
- Push straight to `main` (no pull requests) unless asked otherwise.

## Project

- Fabric mod for Minecraft 26.4, client-side only. Java 25. Build with `./gradlew build`; jar in `build/libs/`.
- Minecraft 26.x is unobfuscated: no mappings, Mojang names (`GuiGraphicsExtractor`, `extractBackground`, ...).
- `./gradlew runClientGameTest` screenshots every restyled screen (needs a display; in headless Linux use Xvfb with
  `-Drenderpearl.vulkan.allowcpudevice=true` and Mesa lavapipe).
- Bump `version` in `gradle.properties` for each release.
- Mouse buttons in 26.x follow SDL: left = 1, right = 3. Use `MouseButtonEvent.isLeftMouse()`, never `button() == 0`.
  In client gametests a real left click is `pressMouse(1)`.
- The visual test (`src/gametest`) also asserts the brewing guide works: manual slot placement, search typing, click-to-fill,
  close/reopen. Run it after GUI changes.
- Settings live in `Config` (config/modern_workstations.json) and are edited in `SettingsScreen` (key K via `Keys`/`OptionsMixin`).
  Every visual feature must respect its toggle. Sprite art is in the `modern_workstations` namespace and swapped in by
  `SpriteSwap` + `GuiSpriteMixin`; never override `minecraft:` assets directly. Regenerate art with `python3 tools/generate_sprites.py`.
- Other mods' screens are left alone. `Compat.sodium()` (property `modern_workstations.assumeSodium` simulates it in tests):
  with Sodium installed the vanilla VideoSettingsScreen is not restyled.
