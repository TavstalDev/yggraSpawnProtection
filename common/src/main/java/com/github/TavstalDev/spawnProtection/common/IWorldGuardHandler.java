package com.github.TavstalDev.spawnProtection.common;

import com.github.TavstalDev.yggraLib.api.IYggraPlugin;
import org.bukkit.Location;

/**
 * Abstraction over the WorldGuard integration used to detect spawn-protected regions.
 * <p>
 * Implementations are specific to the WorldGuard API available on the running server. The
 * {@code wg6} implementation targets legacy WorldGuard, while the {@code wg7} implementation
 * targets modern WorldGuard.
 * </p>
 */
public interface IWorldGuardHandler {

    /**
     * Registers the {@code spawn-protection-enabled} flag with WorldGuard.
     *
     * @param plugin the plugin instance used for logging and lifecycle actions
     */
    void register(IYggraPlugin plugin);

    /**
     * Checks whether a location is inside a region where the {@code spawn-protection-enabled}
     * flag is set to {@code ALLOW}.
     *
     * @param location the location to check
     * @return {@code true} if the location is protected; {@code false} otherwise
     */
    boolean isInProtectedZone(Location location);
}
