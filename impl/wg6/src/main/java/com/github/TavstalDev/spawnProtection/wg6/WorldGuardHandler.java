package com.github.TavstalDev.spawnProtection.wg6;

import com.github.TavstalDev.spawnProtection.common.IWorldGuardHandler;
import com.github.TavstalDev.yggraLib.api.IYggraPlugin;
import com.sk89q.worldguard.bukkit.RegionContainer;
import com.sk89q.worldguard.bukkit.RegionQuery;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * WorldGuard 6 implementation of {@link IWorldGuardHandler}.
 * <p>
 * Used on Minecraft 1.8.8 through 1.12.2 servers, where the flag registry and region queries are
 * accessed through {@link WorldGuardPlugin}.
 * </p>
 */
@SuppressWarnings("unused")
public class WorldGuardHandler implements IWorldGuardHandler {

    /** The custom flag that marks regions granting spawn protection. */
    public StateFlag EnableSpawnProtectionFlag;

    /** {@inheritDoc} */
    @Override
    public void register(IYggraPlugin plugin) {
        FlagRegistry registry = WorldGuardPlugin.inst().getFlagRegistry();
        try {
            // Register a custom flag for spawn protection.
            StateFlag flag = new StateFlag("spawn-protection-enabled", false);
            registry.register(flag);
            EnableSpawnProtectionFlag = flag;
            plugin.logger().info("Hooked into WorldGuard successfully.");
        } catch (FlagConflictException e) {
            plugin.logger().error("Failed to register WorldGuard flags! Unloading...");
            Bukkit.getPluginManager().disablePlugin((JavaPlugin)plugin);
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean isInProtectedZone(Location location) {
        RegionContainer container = WorldGuardPlugin.inst().getRegionContainer();
        RegionQuery query = container.createQuery();

        ApplicableRegionSet regions = query.getApplicableRegions(location);

       return regions.getRegions().stream().anyMatch(region -> region.getFlag(EnableSpawnProtectionFlag) == StateFlag.State.ALLOW);
    }
}
