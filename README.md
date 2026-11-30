<p align="center"><img src="src/main/resources/assets/rotclient/icon.png" alt="Rot Client" width="100"></p>

# Rot Client

Made by **Rot Tools**. The current development build is **Rot Client Illegal for Minecraft 26.3**, ported from the 26.2 rebuild with all 22 modules.

**[Download rot.jar](https://github.com/rot-tools/Rot-Client/releases/download/playtest-26.3-rebuild-dev.3/rot.jar)** · [26.3 playtest notes](https://github.com/rot-tools/Rot-Client/releases/tag/playtest-26.3-rebuild-dev.3) · [Community Discord](https://discord.gg/XFhFukRTrZ)

Use Minecraft 26.3, Java 25, Fabric Loader 0.19.5 or newer and Fabric API for 26.3. Use one Rot Client edition per Prism instance. The Discord icon beside Back in the dashboard opens Minecraft's link confirmation.

The 26.3 port includes the dashboard, HUD editor, and the View Model, Render Optimizer, Animation Fix, Auto Soulcry, Boss ESP and Miniboss ESP modules added after the previous published 26.2 playtest. It adapts input, rendering, resource packs and container hooks for 26.3. All 55 tests passed on dev.2. In a separate 26.3 client, the audit opened 17 settings screens and toggled each module in a local world. [Module-by-module playtest checklist](rebuild-26.3/PORT-26.3.md)

## Previous 26.2 playtest


**[Download Illegal dev.28](https://github.com/rot-tools/Rot-Client/releases/download/playtest-26.2-rebuild-dev.28/RotClientIllegal-0.1.0-dev.28%2Bmc26.2.jar)** · [All four editions](https://github.com/rot-tools/Rot-Client/releases/tag/playtest-26.2-rebuild-dev.28) · [Checksums](https://github.com/rot-tools/Rot-Client/releases/download/playtest-26.2-rebuild-dev.28/SHA256SUMS.txt)

| Edition | Download | Role |
| --- | --- | --- |
| **Rot Client Illegal dev.28** | [Download JAR](https://github.com/rot-tools/Rot-Client/releases/download/playtest-26.2-rebuild-dev.28/RotClientIllegal-0.1.0-dev.28%2Bmc26.2.jar) | Previous published 26.2 test edition, maintained by the project owner. |
| **Rot Client Legal dev.28** | [Download JAR](https://github.com/rot-tools/Rot-Client/releases/download/playtest-26.2-rebuild-dev.28/RotClientLegal-0.1.0-dev.28%2Bmc26.2.jar) | Shared dashboard and HUD foundation, developed by the collaborator. |
| Rot Client+ 2.0.11 | [Reference JAR](https://github.com/rot-tools/Rot-Client/releases/download/playtest-26.2-rebuild-dev.28/RotClientPlus-2.0.11%2Bmc26.2.jar) | Previous full client, preserved as a feature and source reference. |
| Rot Client Lite 2.0.11 | [Reference JAR](https://github.com/rot-tools/Rot-Client/releases/download/playtest-26.2-rebuild-dev.28/RotClient-2.0.11%2Bmc26.2.jar) | Previous HUD/QoL edition, preserved as a reference. |

## Screenshots

Actual Illegal dev.21 screens captured in a local Minecraft world.

![Rot Client dashboard](docs/images/rebuild-26.2/dashboard.png)

| HUD layout editor | Auto Healing settings |
| --- | --- |
| ![HUD layout editor](docs/images/rebuild-26.2/hud-editor.png) | ![Auto Healing module settings](docs/images/rebuild-26.2/auto-healing.png) |

## Features in the current Illegal build

| Module | What it does |
| --- | --- |
| Click GUI | Assign an optional keyboard shortcut to open or close the dashboard. The dashboard also opens with `/rot` or `/rotclient`. |
| Fullbright and Night | Adjust the client lightmap for brighter visibility, use a night sky, and choose whether both effects can run together. |
| Auto Sprint | Sustain vanilla sprint input while enabled. Includes a separate toggle key. |
| AutoCommands | Create, edit and remove command shortcuts. Browse 48 documented warp destinations and aliases. Show warp success or failure feedback with editable colors, opacity, background, duration, scale and position. |
| Auto Loadout | Assign keys to 12 saved loadouts. Configure equip and close delays from 1–8 ticks and maximum delay variety from 1–5 ticks. The menu closes after the switch and aborts when its context changes. |
| Auto Clicker | Independent left/right lanes, keyboard or mouse hold bindings, 5–20 CPS, CPS jitter, block-breaking behavior, Dungeon Breaker guard, item whitelists and Terminator mode. Short mouse taps pass through normally. Repetition starts after a continuous hold of about 180 ms. |
| Daily Reward Claim | Open the daily reward picker from the reward link/book. Show reward icons, titles, rarity, Streak and Best. Select and claim a reward when supported by the reward page. Browser fallback remains available. |
| Legacy SkyBlock Textures | Restore mapped classic item models and manage compatible resource packs. Includes the three Rot dark packs and MSC Black Glass with independent color choices for blocks and panes. The public JAR reads `MSC-Black-Glass-26.2.zip` from the instance's `resourcepacks` folder. |
| Auto Healing | Detect the configured healing item in any of the nine hotbar slots. Use fresh SkyBlock HP/max-HP to check a 1–100% threshold. Separate 1–10 tick sliders control selection, use and return, with a 1–20 second minimum interval and observed item cooldown. Manual hotbar changes cancel the sequence. Missing items keep it idle and reinsertion resumes detection. |
| Inventory Screen | Displays 27 inventory slots and nine hotbar slots with live icons and counts. Move or resize it from the shared HUD editor. |
| Auto Experimentation Table | Replays Chronomatron and Ultrasequencer sequences. Superpairs remembers previously revealed cards and shows their icons and hover details when covered again. |
| Auto Fishing | Configurable pull and recast, optional ability use for recognized catches, and optional Frozen Blaze side steps. |
| Auto Conversation | Continues NPC dialogue from server chat, with green-option, multiple-choice and delay settings. |
| Auto Harp | Plays Melody's Harp by following the changing board and pressing notes when they reach the play row. |
| Trajectories | Previews bow and pearl paths, impacts and hit entities. Supports Terminator spread, color, line width, range and depth controls. |
| Camera Tweaks | Skip the front camera in the F5 cycle, change third-person distance from 3–15 blocks, and optionally ignore camera collision. |

### Visuals and HUD Elements Editor

Search module names, settings and supported HUD elements from the dashboard. Categories remain available for future modules. The rebuild currently contains the sixteen modules listed above.

The shared HUD editor supports hiding, moving and scaling 14 vanilla layers. Select a visible element, drag to move, scroll to resize and use Default to restore its vanilla position and scale. Undo, redo and resets are available. Hide Status Effects applies to the gameplay HUD and the vanilla inventory.

Supported layers are Hotbar, Health Hearts, Hunger, Armor Icons, XP Bar / Level, Air Bubbles, Mount Health, Scoreboard, Boss Bar, Action Bar, Held Item Name, Status Effects, Titles and Player Tab List.

## Install

1. Use **Minecraft 26.2**, **Java 25**, **Fabric Loader 0.19.3+** and **Fabric API for 26.2**.
2. Download one edition from the release and place it in the instance's `minecraft/mods` folder.
3. Enable one Rot edition at a time. Preserve your configuration when upgrading.
4. Open the dashboard with **`/rot`** or **`/rotclient`**. An additional key can be enabled through **Interface → Click GUI**.
5. For MSC Black Glass, keep the original `MSC-Black-Glass-26.2.zip` in `minecraft/resourcepacks`.

New module settings default to off. Your saved choices persist. Preserve the old Plus/Lite configuration files when migrating to the rebuild, which keeps its own edition-specific configuration directories. Illegal is the test-server edition. Legal is the future public HUD/QoL edition and still needs its own gameplay and publication review.

## Current validation

The Java 25 build passes **54 tests** and `verifyEditions`. Illegal and Legal are built from the same shared UI foundation, with Illegal implementation classes excluded from Legal.

The owner reported working Inventory Screen, Auto Experimentation Table, Auto Fishing, Auto Conversation, Auto Harp, Trajectories and Camera Tweaks in successive Minecraft 26.2 playtests. Earlier confirmations include Auto Loadout, Daily Reward Claim, Auto Clicker, per-color Black Glass and Auto Healing timing. The shared Legal build awaits independent gameplay validation.

## Development and responsibilities

- **Owner** develops and playtests **Illegal**.
- **Collaborator** develops and playtests **Legal**.
- Shared dashboard and HUD improvements belong to both editions.
- Review each candidate feature for Legal and test it there separately before accepting it.
- Use `development` as the integration branch and a `codex/` feature branch for individual changes. Fetch before integrating collaborator work. `main` holds tested stable releases.

Open **`rebuild-26.3/` in VS Code** and run `gradlew.bat build` with Java 25. The Illegal artifact is `rebuild-26.3/build/libs/rot.jar`. The 26.2 rebuild sources remain in `rebuild-26.2/`. The root Gradle project builds the previous Plus/Lite line.

[Source/build guide](rebuild-26.2/README.md) · [Team handoff](rebuild-26.2/TEAM_HANDOFF.md) · [Current project state](docs/PROJECT_STATE.md) · [Roadmap](docs/REBUILD_ROADMAP.md) · [Previous Plus/Lite documentation](docs/archive/PLUS_LITE_README.md)

## Credits

Rot Tools maintains the project. The UI font retains its OFL notice, AutoCommands retains its MIT notice, and resource packs retain their attribution. The Illegal edition carries an attribution notice for Starred's Ionic 0.0.3. [License](LICENSE) · [Third-party notices](THIRD_PARTY.md) · [NOTICE](NOTICE)

[Report an issue](https://github.com/rot-tools/Rot-Client/issues) · [Community Discord](https://discord.gg/XFhFukRTrZ) · [Brand palette and icon notes](docs/BRANDING.md)
