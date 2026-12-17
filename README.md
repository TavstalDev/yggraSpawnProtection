# YggraSpawnProtection

![Workflow](https://img.shields.io/github/actions/workflow/status/TavstalDev/yggraSpawnProtection/release.yml?branch=stable&label=build&style=plastic-square)
![CodeFactor](https://www.codefactor.io/repository/github/TavstalDev/yggraSpawnProtection/badge)
![Release](https://img.shields.io/github/v/release/TavstalDev/yggraSpawnProtection?style=plastic-square)
![Downloads](https://img.shields.io/github/downloads/TavstalDev/yggraSpawnProtection/total?style=plastic-square)
![Issues](https://img.shields.io/github/issues/TavstalDev/yggraSpawnProtection?style=plastic-square)
![Code Size](https://img.shields.io/github/languages/code-size/TavstalDev/yggraSpawnProtection)
![License](https://img.shields.io/github/license/TavstalDev/yggraSpawnProtection)

## Description

**YggraSpawnProtection** is a lightweight spawn protection plugin that prevents spawn killing. It is ideal for SkyPvP and KitPvP servers that want to give players a short period of protection after they leave a protected area.

Protection is controlled through WorldGuard regions and the custom `spawn-protection-enabled` flag. When a player leaves a region with the flag set to `allow`, they receive temporary PvP protection for a configurable duration.

## Features

- WorldGuard region-based spawn protection using the `spawn-protection-enabled` flag.
- Configurable protection duration after leaving a protected region.
- Blocks incoming entity damage to protected players, including projectiles.
- Prevents protected players from dealing damage while protected.
- Action bar countdown with the remaining protection time.
- Chat notifications when protection starts, expires or blocks an attack.
- Ignores vanished players and movement caused by teleporting.
- Localized messages with optional per-player locales (English is bundled).
- Optional update checks and debug logging.
- Separate WorldGuard 6 and WorldGuard 7 integrations, selected automatically at runtime.

## Requirements

- **Java 8** or newer.
- A Spigot/Paper-based server running **Minecraft 1.8.8** or newer.
- **[WorldGuard](https://dev.bukkit.org/projects/worldguard)**:
  - WorldGuard **6.2** for Minecraft **1.8.8 - 1.12.2**.
  - WorldGuard **7+** for Minecraft **1.13** and newer.

> **Note:** WorldGuard is declared as a soft dependency in `plugin.yml`, but it is required for the plugin to function. YggraSpawnProtection disables itself on startup when WorldGuard is not installed.

## Installation

1. Download the latest release JAR from the [GitHub Releases page](https://github.com/TavstalDev/yggraSpawnProtection/releases).
2. Place the JAR file into your server's `plugins/` directory.
3. Install **WorldGuard** and start or restart the server.
4. Configure the plugin in `plugins/YggraSpawnProtection/config.yml`.
5. Enable the flag on the regions that should grant spawn protection:
   ```
   /rg flag <region> spawn-protection-enabled allow
   ```

## Usage

1. Create or select a WorldGuard region that should count as a protected spawn area.
2. Set the `spawn-protection-enabled` flag to `allow` on that region.
3. When a player leaves the region, they receive protection for `protectionDuration` seconds.
4. While protected, the player sees the remaining time on their action bar.
5. When the protection expires, the player is notified in chat and on the action bar.

The plugin does not register any commands or permissions of its own; everything is configured through WorldGuard and `config.yml`.

## Configuration

The plugin generates the following `config.yml` on first startup:

```yaml
general:
  locale: eng
  use-player-locale: true
  check-updates: true
  debug-mode: false
  prefix: '&bspawn&3Protection &8»&7'
protectionDuration: 3
```

| Key | Default | Description |
| --- | --- | --- |
| `general.locale` | `eng` | Default locale used by plugin messages. |
| `general.use-player-locale` | `true` | Uses the player's locale when a matching language file exists. |
| `general.check-updates` | `true` | Checks GitHub for a newer release on startup. |
| `general.debug-mode` | `false` | Enables additional debug logging. |
| `general.prefix` | `&bspawn&3Protection &8»&7` | Prefix used by localized plugin messages. |
| `protectionDuration` | `3` | Protection duration in seconds. |

### Localization

Language files are loaded from `plugins/YggraSpawnProtection/lang/`. The bundled `eng.yml` contains the protection messages, action bar messages and time unit names. Use the `%prefix%`, `%time%` and `%player%` placeholders where applicable.

## Project Structure

This repository is a multi-module Gradle project:

- `common` - shared `IWorldGuardHandler` API.
- `wg6` - WorldGuard 6 integration for legacy servers.
- `wg7` - WorldGuard 7 integration for modern servers.
- `plugin` - plugin bootstrap, configuration, listeners, tasks and utilities.

## Building

The project uses the Gradle wrapper and targets Java 8 bytecode.

```bash
./gradlew build
```

The compiled plugin JAR will be available at:

```
plugin/build/libs/yggraSpawnProtection-<version>.jar
```

## Contributing

I welcome contributions! If you have ideas for features, bug fixes, or improvements, please consider contributing to the project.

1.  **Fork** the repository on GitHub.
2.  **Create a new branch** for your feature or bug fix (e.g., `feature/add-category` or `fix/gui-bug`).
3.  **Commit** your changes with clear, concise, and descriptive commit messages.
4.  **Push** your branch to your forked repository.
5.  **Open a Pull Request** to the `main` branch of this repository, describing your changes.

## License

This project is licensed under the **GNU General Public License v3.0**. You can find the full license text in the `LICENSE` file within this repository.

## Contact

For any questions, bug reports, or feature requests, please use the [GitHub issue tracker](https://github.com/TavstalDev/yggraSpawnProtection/issues).
