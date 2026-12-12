package com.github.TavstalDev.spawnProtection;

import com.github.TavstalDev.spawnProtection.common.IWorldGuardHandler;
import com.github.TavstalDev.spawnProtection.config.SpawnProtectionConfig;
import com.github.TavstalDev.spawnProtection.events.PlayerEventListener;
import com.github.TavstalDev.spawnProtection.tasks.ActionBarTask;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.scheduler.IScheduler;
import com.github.TavstalDev.yggraLib.api.scheduler.ITask;
import com.github.TavstalDev.yggraLib.bootstrap.YggraPlugin;
import com.github.TavstalDev.yggraLib.bukkit.utils.VersionUtils;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

/**
 * Main entry point for the YggraSpawnProtection plugin.
 * <p>
 * The plugin grants temporary PvP protection to players who leave a WorldGuard region where the
 * {@code spawn-protection-enabled} flag is set to {@code ALLOW}. Active protection and teleport
 * state are tracked in memory, while the remaining protection time is shown on the action bar.
 * </p>
 */
public final class SpawnProtection extends YggraPlugin<SpawnProtectionConfig> {
    /** Singleton plugin instance. */
    public static SpawnProtection instance;
    /** Shared Bukkit plugin manager reference. */
    public static final PluginManager pluginManager = Bukkit.getPluginManager();
    /** Version-specific WorldGuard integration used to query protected regions. */
    @Getter
    private IWorldGuardHandler worldGuardHandler;
    /** Repeating task that updates protection action bars. */
    private ITask actionBarTask;

    /** {@inheritDoc} */
    @Override
    public String downloadUrl() {
        return "https://api.github.com/repos/TavstalDev/yggraSpawnProtection/releases/latest";
    }

    /**
     * Creates the plugin and registers its bStats plugin ID.
     */
    public SpawnProtection() {
        super(27771);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Loads the plugin configuration and verifies that WorldGuard is installed before the platform
     * services are initialized.
     * </p>
     */
    @Override
    public boolean onPrePluginEnable() {
        instance = this;
        _config = new SpawnProtectionConfig(this);
        _config.load();

        if (!pluginManager.isPluginEnabled("WorldGuard")) {
            _logger.error("WorldGuard is not installed, unloading...");
            pluginManager.disablePlugin(this);
            return false;
        }

        return true;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Validates the server version and localizations, registers the event listener, starts the
     * action bar task, and performs an optional update check.
     * </p>
     */
    @Override
    public void onPluginEnable() {
        _logger.info("Loading...");
        if (!VersionUtils.isAtLeast(1, 8)) {
            _logger.error("The plugin is not compatible with legacy versions of Minecraft. Please use a newer version of the game.");
            pluginManager.disablePlugin(this);
            return;
        }

        ITranslationService translator = getService(ITranslationService.class);
        if (translator == null) {
            _logger.error("Failed to load localizations... Unloading...");
            pluginManager.disablePlugin(this);
            return;
        }

        // Register event listeners.
        new PlayerEventListener(this);

        IScheduler scheduler = getService(IScheduler.class);
        if (actionBarTask != null && !actionBarTask.isCancelled())
            actionBarTask.cancel();
        assert scheduler != null;
        actionBarTask = scheduler.runRepeating(new ActionBarTask(), 20L, 20L); // Runs every second.

        _logger.info("Successfully loaded.");

        // Check for updates if enabled in configuration
        if (config().general.isCheckForUpdates()) {
            isUpToDate().thenAccept(upToDate -> {
                if (upToDate == null)
                    return;

                if (upToDate) {
                    _logger.ok("Plugin is up to date!");
                    return;
                }

                _logger.warn("A new version of the plugin is available at: " + downloadUrl());
            }).exceptionally(e -> {
                _logger.error("Failed to determine update status: " + e.toString());
                return null;
            });
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Cancels the action bar task before the plugin shuts down.
     * </p>
     */
    @Override
    public void onPluginDisable() {
        if (actionBarTask != null && !actionBarTask.isCancelled())
            actionBarTask.cancel();
        _logger.info("Successfully unloaded.");
    }

    /**
     * {@inheritDoc}
     * <p>
     * Loads the WorldGuard implementation that matches the running server version and registers
     * the spawn protection flag.
     * </p>
     */
    @Override
    public void onLoad() {

        try
        {
            String className = "com.github.TavstalDev.spawnProtection.wg6.WorldGuardHandler";
            if (VersionUtils.isAtLeast(1, 13))
                className = "com.github.TavstalDev.spawnProtection.wg7.WorldGuardHandler";
            worldGuardHandler = (IWorldGuardHandler)Class.forName(className).getDeclaredConstructor().newInstance();
            worldGuardHandler.register(this);
        }
        catch (Exception ex) {
            _logger.error("Failed to hook into WorldGuard, unloading...", ex);
            pluginManager.disablePlugin(this);
        }
    }
}