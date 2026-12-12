package com.github.TavstalDev.spawnProtection.wg7;

import com.github.TavstalDev.spawnProtection.common.IWorldGuardHandler;
import com.github.TavstalDev.yggraLib.api.IYggraPlugin;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * WorldGuard 7 implementation of {@link IWorldGuardHandler}.
 * <p>
 * Used on Minecraft 1.13 and newer servers, where the flag registry and region queries are
 * accessed through the {@link WorldGuard} API.
 * </p>
 */
@SuppressWarnings("unused")
public class WorldGuardHandler implements IWorldGuardHandler {

    /** The custom flag that marks regions granting spawn protection. */
    public StateFlag EnableSpawnProtectionFlag;

    /** {@inheritDoc} */
    @Override
    public void register(IYggraPlugin plugin) {
        FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();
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
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();
        ApplicableRegionSet regions = query.getApplicableRegions(BukkitAdapter.adapt(location));
        return regions.getRegions().stream().anyMatch(region -> region.getFlag(EnableSpawnProtectionFlag) == StateFlag.State.ALLOW);
    }
}
