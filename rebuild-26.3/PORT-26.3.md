# Rot for Minecraft 26.3

The 26.3 project starts from the current 26.2 Illegal dev.34 source, including its local changes. Build from `rebuild-26.3` with Java 25, Fabric Loader 0.19.5, and Fabric API 0.160.5+26.3. The Rot build produces `build/libs/Rot.jar`. Minecraft 26.3 is the sole active development target. Pass `-PmscBlackGlassPack=<path-to-source-zip>` to include the existing Black Glass assets.

## Port order and gameplay checks

| Area | Module | Gameplay check |
| --- | --- | --- |
| Dashboard | Click GUI | Open with /rot and /rotclient. Check search, mouse clicks and an assigned shortcut. |
| HUD | HUD Elements Editor | Toggle an element, move and scale it, and reopen the editor to check persistence. |
| HUD | Inventory Screen | Toggle the overlay and drag it in the editor. Check item count and scaling. |
| Render | Fullbright and Night | Toggle each option independently and verify it restores vanilla on disable. |
| Render | Camera Tweaks | Cycle viewpoints and test camera distance and collision. |
| Render | Trajectories | Hold a bow and a pearl. Check lines, impact markers and depth. |
| Render | View Model | Test position, scale, rotation, bare arm, equip animation and swing options. |
| Render | Render Optimizer | Try particles, entity effects, fog and HUD overlays one at a time. |
| Render | Animation Fix | Check crouching/swimming and SkyBlock Only behavior. |
| Resources | Legacy SkyBlock Textures | Reload packs, check legacy items and test Black Glass by color. |
| Input | Auto Sprint | Verify its toggle key and normal sprint after disabling. |
| Input | AutoCommands | Try a shortcut and a manually typed warp. Check popup feedback. |
| Input | Auto Clicker | Test a short click and held input with left/right mouse and keyboard bindings. |
| Inventory | Auto Loadout | Test selecting a loadout and closing the menu. |
| Inventory | Daily Reward Claim | Check direct selection and reward icons. |
| Inventory | Auto Experimentation Table | Test all three games and remembered pairs. |
| Utilities | Auto Conversation | Test dialogue choices and disable during a conversation. |
| Utilities | Auto Harp | Verify the play row and that leaving the menu clears the state. |
| Fishing | Auto Fishing | Test pull, recast, held-item checks and each optional setting independently. |
| Combat | Auto Healing | Check the health threshold, wand selection, fixed delays, slot restore and manual cancellation. |
| Slayer | Auto Soulcry | Verify a supported katana, own boss detection, cooldown and each activation mode. |
| Slayer | Boss ESP | Verify own boss, color, tracer and depth settings. |
| Slayer | Miniboss ESP | Verify ordinary and special colors, cleanup on death and world changes. |

Run the Gradle build and edition checks before placing the JAR in Prism. Test loading with 26.3 before testing SkyBlock-specific behavior. The existing Plus build shares the client role in the test profile, so preserve it in a backup before activating the port.

## First playtest

Installed `rot.jar` in Prism's 26.3 Test profile. The 55 Gradle tests and edition checks passed. A separate Fabric 26.3 startup loaded the Illegal edition and game resources. The table lists gameplay checks still to run.

## Module audit, dev.2

Reviewed the 22 module entry points against Minecraft 26.3, including input, container clicks, rendering, resource packs and server message handling. Corrected the version displayed in the dashboard, the Experimentation Table click guard for the shared mouse and keyboard path, Auto Clicker mouse polling after focus changes, and whitespace parsing in the shared Slayer boss owner label.

The build passed all 55 tests and edition checks. A separate 26.3 client loaded 34 mixin target classes, opened the dashboard and ran 17 settings actions, then enabled and disabled each of the 22 modules individually in a local world. This checked loading and toggle behavior. The server-specific scenarios in the table still require gameplay coverage.

## Dev.3 dashboard invite

The Discord icon beside Back uses the original Rot Client glyph and opens Minecraft's link confirmation for the new server invite. [Community Discord](https://discord.gg/XFhFukRTrZ)

The GitHub playtest JAR uses the instance's `resourcepacks/MSC-Black-Glass-26.2.zip` as the optional Black Glass texture source. The local Prism build includes the existing source ZIP.
