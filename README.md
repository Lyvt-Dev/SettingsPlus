# Ly+ Settings
**Version 2.1.0 (reconstructed)** — Minecraft Paper / Purpur **1.21.4+**, Java **21+**. Developed by **Lyvt-Dev**.

The central hub for the modular **Ly+** plugin suite, restored from public 1.7.x–2.0.0 release notes. This is new source code, **not** the original recovered source.

## Features
- 54-slot personal settings GUI: `/settings` (`/s`, `/prefs`, `/preferences`).
- Independent packet-based global, server-prefix and player-chat filters (all OFF by default).
- Modular public `LyPlusAddon` API and thread-safe `AddonRegistry`.
- Bottom-row addon navigation, addon-controlled slots, menu and click callbacks.
- JSON player preferences: booleans, integers, freeform addon data.
- English/German messages, adjustable settings slots, configurable prefix.
- `/settings addons` and operator-only `/settings reload`.
- ProtocolLib is optional; when missing, only chat filters are unavailable.

## Installation
1. Use **Paper or Purpur 1.21.4+** with Java 21 or newer.
2. Install ProtocolLib **5.4.0+** if you want packet-based chat filters.
3. Download `LyPlusSettings-2.1.0.jar` from GitHub Releases and copy it into `plugins/`.
4. Restart the server, edit `plugins/LyPlusSettings/config.yml`, then run `/settings reload`.

## Building
```bash
mvn clean verify
```
Result: `target/LyPlusSettings-2.1.0.jar`.

GitHub Actions builds on pushes to main and uploads a JAR artifact. Pushing a `v2.1.0` tag creates a GitHub Release **after** compilation and tests succeed.

## Addon integration
- Add `LyPlusSettings` to your addon `paper-plugin.yml` dependencies and compile against the API.
- Call `LyPlusSettings.getInstance().getAddonRegistry().register(addon)` from addon startup.
- Provide `getAddonId()`, `getDisplayName()`, `getVersion()`, `getIcon()`.
- Optionally implement `getSettingsSlot()`, `renderSettings()`, `onSettingsClick()`, `openAddonMenu()` and `reloadAddonConfig()`.
- Call `unregister(id)` when disabling your addon.
- Player data is available through `getPlayerData(player)`, `updateBool()`, `updateInt()`, and `updateAddonData()`.
- GUI operations must run on the Minecraft server thread. The registry is thread-safe, not Bukkit inventory operations.

## Migration / limitations
2.0.0 introduced a new data model incompatible with 1.x. Back up your entire plugin data directory before installing. The reconstructed core expects `data.json` and does not silently delete old `settings.json`. Old monolithic TPA, Friends, Messages and Homes are **separate addons**, not part of this JAR. Existing addon binaries may require rebuilding against this reconstructed interface. Chat filters match standard ProtocolLib chat and system-chat packets; exotic chat plugins may require additional handling.

## Commands
| Command | Permission |
| --- | --- |
| `/settings` | `settings.use` |
| `/settings addons` | `settings.use` |
| `/settings reload` | `settings.admin` |

Made with ❤️ by **Lyvt** — [lyvt.dev](https://lyvt.dev)
