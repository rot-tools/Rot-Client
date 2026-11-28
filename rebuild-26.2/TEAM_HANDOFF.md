# Team handoff for Minecraft 26.2

Updated 2026-11-28.

## Message for the collaborator

We are actively developing the Minecraft 26.2 rebuild of Rot Client. I will
continue implementing and playtesting the Illegal edition. Please take ownership
of the Legal edition.

Both editions share the dashboard, theme, search and HUD editor. Illegal currently
contains sixteen modules. Legal dev.28 contains the shared UI/HUD foundation.
The previous Plus and Lite 2.0.11 builds remain available as references.

Start from development and open rebuild-26.2 as your VS Code project. Shared UI
and HUD code lives in src/main. Illegal implementation code and mixins live in
src/illegal. The root Gradle project is the earlier Plus/Lite build.

First, test Legal dev.28 with a clean configuration. Verify /rot and /rotclient,
search, category navigation, HUD visibility, dragging, scaling, Default, undo/redo,
inventory status-effect hiding and persistence. Record actual game results.

For each proposed Legal feature, review its behavior and suitability, implement
the appropriate version, and playtest it separately. A passing Illegal test alone
does not validate Legal. Coordinate shared UI edits and fetch before integration.

Use a codex/ feature branch from development. Run gradlew.bat build inside
rebuild-26.2 with Java 25. This runs the tests and verifyEditions. Merge reviewed
work back into development. Keep main for tested stable releases.

The owner reported working Inventory Screen, Auto Experimentation Table,
Auto Fishing, Auto Conversation, Auto Harp, Trajectories and Camera Tweaks.
The Java 25 build passes 54 tests and edition checks. Legal needs its own
gameplay pass.

[Downloads](https://github.com/rot-tools/Rot-Client/releases/tag/playtest-26.2-rebuild-dev.28) · [Feature list](../README.md) · [Roadmap](../docs/REBUILD_ROADMAP.md)

## Build and source map

| Location inside rebuild-26.2 | Purpose |
| --- | --- |
| src/main/java/fi/rotclient/rebuild | Shared dashboard, rendering, search, HUD configuration and entrypoint |
| src/illegal/java/fi/rotclient/rebuild/illegal | Illegal module implementations, settings and runtime hooks |
| src/test/java | Automated tests |
| build.gradle | Edition packaging and verifier |
| build/libs | Generated playable JARs |

Use the original resource ZIP with the optional mscBlackGlassPack Gradle property
when reproducing the owner's bundled local build. Public builds use the local
resource-pack fallback. [Build instructions](README.md)
