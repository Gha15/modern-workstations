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
