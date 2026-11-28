# Current Rot Client project state

Updated 2026-11-28, Europe/Helsinki.

| Area | Current state |
| --- | --- |
| Active version | Minecraft 26.2 |
| Main development edition | Rot Client Illegal dev.28 |
| Legal edition | Shared dashboard and HUD foundation, dev.28 |
| Previous client line | Plus and Lite 2.0.11 preserved as references |
| Integration branch | development |
| Working feature branch | codex/26.2-client-rebuild |
| Build | Java 25, Gradle 9.5.1, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.2 |
| Validation | 54 automated tests and edition checks pass |
| Publication | [Current playtest](https://github.com/rot-tools/Rot-Client/releases/tag/playtest-26.2-rebuild-dev.28) |

Illegal contains sixteen modules plus the shared dashboard and 14-layer
HUD editor. [The README lists each feature](../README.md).

The owner reported that the seven modules added since dev.21 worked in their
Minecraft 26.2 playtests, including Camera Tweaks in dev.28. Legal remains the
shared dashboard and HUD foundation and awaits its own gameplay pass.

The next phase is to test the latest slice, fix reported issues, then restore
one selected feature at a time. The owner works on Illegal and the collaborator
on Legal. [Team workflow](../rebuild-26.2/TEAM_HANDOFF.md).

[Current roadmap](REBUILD_ROADMAP.md) · [Previous Plus/Lite state](archive/PLUS_LITE_PROJECT_STATE.md)
