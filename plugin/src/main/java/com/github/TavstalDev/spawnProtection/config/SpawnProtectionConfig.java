package com.github.TavstalDev.spawnProtection.config;

import com.github.TavstalDev.spawnProtection.SpawnProtection;
import com.github.TavstalDev.spawnProtection.config.models.GeneralConfig;
import com.github.TavstalDev.yggraLib.bootstrap.YggraConfig;

/**
 * Configuration model backed by {@code config.yml}.
 * <p>
 * Exposes general plugin settings and the duration of the temporary protection granted after a
 * player leaves a protected region.
 * </p>
 */
public class SpawnProtectionConfig extends YggraConfig {

    /**
     * Creates the configuration and binds it to {@code config.yml}.
     *
     * @param plugin the plugin instance that owns this configuration
     */
    public SpawnProtectionConfig(SpawnProtection plugin) {
        super(plugin, "config.yml", null);
    }

    /** General plugin settings. */
    public GeneralConfig general;
    /** Protection duration in seconds. */
    public int protectionDuration;

    /**
     * {@inheritDoc}
     * <p>
     * Loads the {@code general} section and resolves {@code protectionDuration}, defaulting to
     * {@code 3} seconds.
     * </p>
     */
    @Override
    protected void loadDefaults() {
        general = new GeneralConfig(this);
        protectionDuration = resolveGet("protectionDuration", 3);
    }
}
