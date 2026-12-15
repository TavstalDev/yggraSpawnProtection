# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.2.1] - 2026-12-15

### Changed

- Updated yggraLib to `0.1.4`.

## [1.2.0] - 2026-12-12

### Added

- Version-specific WorldGuard integrations: WorldGuard 6 for Minecraft 1.8.8–1.12.2 and WorldGuard 7 for Minecraft 1.13 and newer.
- `common` module containing the shared `IWorldGuardHandler` abstraction.
- Action bar display with the remaining protection time and an expiration notice.
- Localized duration formatting for days, hours, minutes and seconds.
- Projectile-aware damage handling, so protected players also cannot deal damage through arrows and other projectiles.
- Feedback when a protected player tries to attack another player.
- Dependabot configuration and a label-sync workflow.
- Javadoc coverage for plugin, configuration, event, manager, task, utility and WorldGuard integration classes.

### Changed

- Migrated from MineCoreLib to yggraLib; the plugin now extends `YggraPlugin` and uses yggraLib scheduling, localization, chat and action bar services.
- Renamed the plugin from **SpawnProtection** to **YggraSpawnProtection** and moved the package from `io.github.tavstaldev.spawnProtection` to `com.github.TavstalDev.spawnProtection`.
- Restructured the build into the `common`, `wg6`, `wg7` and `plugin` modules, targeting Java 8 bytecode with a Java 25 toolchain.
- Reworked configuration into a nested `general` section with `locale`, `use-player-locale`, `check-updates`, `debug-mode` and `prefix` options; `protectionDuration` remains a top-level option.
- Protection state is now stored as epoch milliseconds, and teleport state is cleared when a player disconnects.
- Damage handling now uses `EntityDamageByEntityEvent` at `HIGHEST` priority and blocks both incoming and outgoing PvP damage for protected players.
- Protection messages now use the formatted duration and are not repeated while protection is refreshed.
- Updated plugin metadata: API version `1.13`, website <https://tavstal.eu/>, and update checks against the GitHub releases API.
- Updated the Gradle wrapper to 9.8.2 and dependencies to yggraLib `0.1.3`, Adventure `4.26.1`, Lombok `1.18.46` and JetBrains annotations `26.1.0`.
- Replaced the release workflow with a stable-release workflow that generates a categorized changelog.
- Expanded the README with requirements, usage, configuration, project structure and build instructions.

### Removed

- Removed the bundled Hungarian localization; only English is bundled.
- Removed the legacy `CacheCleanTask`, `Metrics` class and bundled MineCoreLib JAR; metrics are provided through yggraLib.
- Removed player join/quit marking logic in favor of direct cache cleanup.

## [1.1.1] - 2025-10-29

### Added

- bStats metrics integration for anonymous usage statistics.

### Changed

- Updated the plugin version and metrics plugin ID.

## [1.1.0] - 2025-10-20

### Added

- Vanish detection, so vanished players are ignored by spawn protection logic.
- Player cache manager for protection and teleport state, with a scheduled cache cleanup task.
- English and Hungarian localization with optional per-player locales.
- Configuration options for locale, player locale usage, update checks, debug mode, message prefix and protection duration.
- Update check on plugin startup.
- GitHub Actions release workflow.
- README and GNU General Public License v3.0.

### Changed

- Player event handling now uses cached state, ignores teleport-induced movement events, and only applies to survival and adventure players.
- Protection now expires after the configured duration and uses localized messages.

## [1.0.0] - 2025-09-12

### Added

- Initial release of SpawnProtection.
- WorldGuard `spawn-protection-enabled` region flag.
- Temporary PvP protection after leaving a protected region.
- Configurable locale, update checks, debug mode and message prefix.
- Hungarian localization.

[1.2.1]: https://github.com/TavstalDev/yggraSpawnProtection/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/TavstalDev/yggraSpawnProtection/compare/v1.1.1...v1.2.0
[1.1.1]: https://github.com/TavstalDev/yggraSpawnProtection/compare/v1.1.0...v1.1.1
[1.1.0]: https://github.com/TavstalDev/yggraSpawnProtection/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/TavstalDev/yggraSpawnProtection/releases/tag/v1.0.0
