package com.github.TavstalDev.spawnProtection.utils;

import org.bukkit.entity.Player;
import org.bukkit.metadata.MetadataValue;

import java.util.Optional;

/**
 * Utility methods for handling player vanish status.
 * <p>
 * Vanished players are ignored by the spawn protection movement logic.
 * </p>
 */
public class VanishUtil {

    /**
     * Checks whether a player is vanished by inspecting the {@code vanished} metadata value.
     *
     * @param player The player to check.
     * @return {@code true} if the player is vanished; {@code false} otherwise.
     */
    public static boolean isVanished(Player player) {
        Optional<MetadataValue> vanishedMeta = player.getMetadata("vanished").stream()
                .filter(MetadataValue::asBoolean)
                .findFirst();
        return vanishedMeta.isPresent();
    }
}
