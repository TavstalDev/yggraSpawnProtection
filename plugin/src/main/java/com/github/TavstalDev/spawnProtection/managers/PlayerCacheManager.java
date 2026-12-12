package com.github.TavstalDev.spawnProtection.managers;

import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * In-memory cache for player-related spawn protection state.
 * <p>
 * Tracks protection expiration times and players who are currently teleporting. Teleport state is
 * used to ignore the first movement event that follows a teleport, preventing protection from
 * being granted or refreshed by the teleport itself.
 * </p>
 */
public class PlayerCacheManager {
    /** Player protections mapped to their expiration time in epoch milliseconds. */
    private static final Map<UUID, Long> _protections = new HashMap<>();
    /** Players who are currently teleporting. */
    private static final Set<UUID> _teleportingPlayers = new HashSet<>();

    //#region Protections

    /**
     * Sets or refreshes the protection expiration time for a player.
     *
     * @param playerId The UUID of the player.
     * @param time The protection expiration time in epoch milliseconds.
     */
    public static void setProtection(UUID playerId, long time) {
        _protections.put(playerId, time);
    }

    /**
     * Removes the protection cooldown for a player.
     *
     * @param playerId The UUID of the player.
     */
    public static void removeProtection(UUID playerId) {
        _protections.remove(playerId);
    }

    /**
     * Checks if a player is currently protected.
     *
     * @param playerId The UUID of the player.
     * @return {@code true} if the protection is still active, {@code false} if it has expired, or
     *         {@code null} if no protection is set.
     */
    public static @Nullable Boolean isProtected(UUID playerId) {
        if (!_protections.containsKey(playerId))
            return null;

        long cooldownTime = _protections.get(playerId);
        long currentTime = System.currentTimeMillis();
        return currentTime < cooldownTime; // Check if current time is before the cooldown time
    }

    /**
     * Retrieves a copy of the map containing player protections and their expiration times.
     * This method ensures that the original map remains unmodifiable by external callers.
     *
     * @return A new map containing the UUIDs of players as keys and their protection expiration times as values.
     */
    public static Map<UUID, Long> getProtections() {
        return new HashMap<>(_protections);
    }
    //#endregion

    //#region Teleporting

    /**
     * Marks a player as teleporting.
     *
     * @param playerId The UUID of the player.
     */
    public static void addTeleporting(UUID playerId) {
        _teleportingPlayers.add(playerId);
    }

    /**
     * Removes the teleporting status of a player.
     *
     * @param playerId The UUID of the player.
     */
    public static void removeTeleporting(UUID playerId) {
        _teleportingPlayers.remove(playerId);
    }

    /**
     * Checks if a player is currently teleporting.
     *
     * @param playerId The UUID of the player.
     * @return True if the player is teleporting, false otherwise.
     */
    public static boolean isTeleporting(UUID playerId) {
        return _teleportingPlayers.contains(playerId);
    }
    //#endregion
}