# HeadsUp Alerts

**English** | [日本語](README.ja.md)

A client-side quality-of-life mod for Fabric. Nothing needs to be installed on the server.

- **Durability warning**: a message and a sound when the item in your main hand or off hand, or a piece of armor, drops to 10% durability or less.
- **Death location**: when you die, the coordinates and dimension are shown in your own chat only.
- **In-game settings**: no need to edit config files.

The mod is available in English and Japanese, following your game language.

## Installation

Install Fabric Loader and Fabric API, then put the jar for your version into the `mods` folder.

| Minecraft | jar | Java |
|---|---|---|
| 1.21 – 1.21.11 | [`dist/headsup-alerts-1.1.0+mc1.21.x.jar`](dist/headsup-alerts-1.1.0+mc1.21.x.jar) | 21 or later |
| 26.1 – 26.4.1 | [`dist/headsup-alerts-1.1.0+mc26.x.jar`](dist/headsup-alerts-1.1.0+mc26.x.jar) | 25 or later |

## Settings

Type `/headsup` in the in-game chat to open the settings screen. If you have [Mod Menu](https://modrinth.com/mod/modmenu) (optional), you can also open it from the settings button in the mod list.

You can change the durability warning, the remaining durability that triggers it (1–50%), the warning sound and the death location message. Changes apply immediately and are saved to `config/headsup_alerts.properties` when you close the screen.

## Compatibility

The mod uses no mixins, key bindings or custom HUD rendering, and adds no items or blocks, so conflicts with other mods are unlikely.

## Building (JDK 25)

```sh
./gradlew build
```

In-game automated test (launches the game):

```sh
./gradlew :mc26:runClientGameTest -Pgametest
```

## License

[MIT](LICENSE)
