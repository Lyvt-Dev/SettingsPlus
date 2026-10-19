# Ly+ Settings v2.1.0 — Recovery Update

**Built from scratch in Java 21 by Lyvt-Dev.** This release reconstructs the modular Ly+ Settings 2.x core from historical release documentation. The original source code was lost, so this is a replacement implementation rather than an exact binary-for-binary recreation.

### Features
- **Settings GUI:** 54-slot inventory with configurable chat filter toggle positions and visible toggle states.
- **Addon ecosystem:** public `LyPlusAddon` interface, thread-safe `AddonRegistry`, addon item injection, GUI callbacks and bottom navigation icons.
- **Shared player preferences:** per-player booleans, integers and add-on data strings stored in `data.json`, with asynchronous atomic saves.
- **Commands:** `/settings` (aliases `/s`, `/prefs`, `/preferences`), `/settings addons`, `/settings reload` registered through Paper Brigadier.
- **Chat filters:** independent global, player-chat and configurable server-prefix filtering through ProtocolLib; off by default.
- **Localization:** English and German `config.yml` messages with editable prefixes and menu positions.
- **Maintainability:** Maven source project and automated GitHub Actions Java build.

### Requirements
- Paper or Purpur **1.21.4+**
- **Java 21+**
- ProtocolLib **5.4.0+** for packet-based chat filtering (optional for other features)

### Installation
1. Back up any older Settings+/Ly+ settings directories and player data.
2. Drop `LyPlusSettings-2.1.0.jar` into the server's `plugins/` directory.
3. Install a compatible ProtocolLib JAR if chat filtering is required.
4. Restart the server, edit `plugins/LyPlusSettings/config.yml` as needed and use `/settings reload`.

### Important compatibility notes
- Old 1.x player-data schemas are **not automatically migrated**.
- TPA, Friends, Messages and Homes are separate addon projects in the 2.x ecosystem and **are not included in this core JAR**.
- Third-party Ly+ addons previously compiled against the lost API may require recompilation.
- This version passes the automated Maven build; real-server gameplay, UI, ProtocolLib packet compatibility and multi-addon tests remain to be verified.

**Developer:** Lyvt / Lyvt-Dev · **Source:** https://github.com/Lyvt-Dev/settingsplus
