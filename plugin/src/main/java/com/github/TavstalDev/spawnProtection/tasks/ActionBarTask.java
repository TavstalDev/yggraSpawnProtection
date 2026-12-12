package com.github.TavstalDev.spawnProtection.tasks;

import com.github.TavstalDev.spawnProtection.SpawnProtection;
import com.github.TavstalDev.spawnProtection.common.IWorldGuardHandler;
import com.github.TavstalDev.spawnProtection.managers.PlayerCacheManager;
import com.github.TavstalDev.spawnProtection.utils.TimeUtil;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.scheduler.YggraTask;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bukkit.services.IChatService;
import com.github.TavstalDev.yggraLib.shadow.yggraActionBar.api.IActionBar;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

/**
 * A task that periodically updates players' action bars with their spawn protection status.
 * This task checks the remaining protection time for each player and displays the appropriate
 * message on their action bar. If the protection time has expired, it removes the protection
 * and notifies the player.
 */
public class ActionBarTask extends YggraTask {

    private final ITranslationService translator;
    private final IChatService chatService;
    private final IActionBar actionBar;

    /**
     * Creates the task and resolves the localization, chat, and action bar services.
     */
    public ActionBarTask() {
        translator = SpawnProtection.instance.getService(ITranslationService.class);
        chatService = SpawnProtection.instance.getService(IChatService.class);
        actionBar = SpawnProtection.instance.getService(IActionBar.class);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Iterates through all players with active spawn protection, updates their action bar with the
     * remaining protection time, and clears expired protection. Players who are inside a protected
     * region are skipped.
     * </p>
     */
    @Override
    public void run() {
        // Retrieve the current list of players with active protections

        Map<UUID, Long> protections = PlayerCacheManager.getProtections();
        if (protections.isEmpty())
            return;

        long currentTime = System.currentTimeMillis();

        // Iterate through each player with active protection
        Server server = SpawnProtection.instance.getServer();
        IWorldGuardHandler wgHandler = SpawnProtection.instance.getWorldGuardHandler();
        for (UUID uuid : protections.keySet()) {
            Player player = server.getPlayer(uuid);
            if (player == null || !player.isOnline())
                continue;

            long protectionTime = protections.get(uuid);
            long timeLeft = protectionTime - currentTime;

            // Handle expired protection
            if (timeLeft <= 0) {
                PlayerCacheManager.removeProtection(uuid);

                // Skip if the player is in a region with spawn protection enabled
                if (wgHandler.isInProtectedZone(player.getLocation()))
                    continue;

                // Notify the player that their protection has expired
                actionBar.send(player, translator.localize(uuid, "action-bar-unprotected"));
                chatService.sendLocalizedMsg(player, "protection-expired");
                continue;
            }

            // Skip if the player is in a region with spawn protection enabled
            if (wgHandler.isInProtectedZone(player.getLocation()))
                continue;

            // Format the remaining time and update the player's action bar
            String time = TimeUtil.formatDate(player, timeLeft + 1000L, translator); // Adding 1 second to avoid showing 0 seconds remaining
            actionBar.send(player, translator.localize(uuid, "action-bar-protected", MapUtil.of("time", time)));
        }
    }
}