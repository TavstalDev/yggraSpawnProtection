package com.github.TavstalDev.spawnProtection.utils;

import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Utility methods for formatting durations with localized unit names.
 */
public class TimeUtil {

    /**
     * Formats a duration into a localized representation of days, hours, minutes, and seconds.
     * <p>
     * Zero-value units are omitted, except that seconds are always shown when the duration is
     * shorter than one minute.
     * </p>
     *
     * @param player     The player for whom the duration should be localized.
     * @param timestamp  The duration in milliseconds to be formatted.
     * @param translator The translation service used to localize unit names.
     * @return A localized string representing the formatted duration.
     */
    public static String formatDate(Player player, long timestamp, ITranslationService translator) {
        final UUID uuid = player.getUniqueId();
        final long seconds = timestamp / 1000L;
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0)
            sb.append(translator.localize(uuid, "time.days", MapUtil.of("time", String.valueOf(days)))).append(" ");
        if (hours > 0)
            sb.append(translator.localize(uuid, "time.hours", MapUtil.of("time", String.valueOf(hours)))).append(" ");
        if (minutes > 0)
            sb.append(translator.localize(uuid, "time.minutes", MapUtil.of("time", String.valueOf(minutes)))).append(" ");
        if (secs > 0 || (days == 0 && hours == 0 && minutes == 0))
            sb.append(translator.localize(uuid, "time.seconds", MapUtil.of("time", String.valueOf(secs)))).append(" ");

        return sb.toString().trim();
    }
}
