package com.github.TavstalDev.spawnProtection.events;

import com.github.TavstalDev.spawnProtection.SpawnProtection;
import com.github.TavstalDev.spawnProtection.common.IWorldGuardHandler;
import com.github.TavstalDev.spawnProtection.managers.PlayerCacheManager;
import com.github.TavstalDev.spawnProtection.utils.TimeUtil;
import com.github.TavstalDev.spawnProtection.utils.VanishUtil;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bukkit.services.IChatService;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.UUID;

/**
 * Event listener for handling player-related events in the SpawnProtection plugin.
 * <p>
 * Applies spawn protection when players leave protected WorldGuard regions, blocks PvP damage
 * involving protected players, and keeps the player cache in sync with teleports and disconnects.
 * </p>
 */
public class PlayerEventListener implements Listener {

    private final SpawnProtection plugin;
    private final ITranslationService translator;
    private final IChatService chatService;

    /**
     * Creates the listener and registers it with the Bukkit plugin manager.
     *
     * @param plugin the plugin instance that provides services and configuration
     */
    public PlayerEventListener(SpawnProtection plugin) {
        this.plugin = plugin;
        this.translator = plugin.getService(ITranslationService.class);
        this.chatService = plugin.getService(IChatService.class);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Grants spawn protection when a player leaves a region with the spawn protection flag enabled.
     * <p>
     * Only survival and adventure players are considered. Vanished players and the first movement
     * after a teleport are ignored.
     * </p>
     *
     * @param event The PlayerMoveEvent triggered when a player moves.
     */
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        // Ignore if the player is in creative or spectator mode
        if (!(player.getGameMode() == GameMode.ADVENTURE || player.getGameMode() == GameMode.SURVIVAL))
            return;

        // Ignore if the player is in vanish
        if (VanishUtil.isVanished(player))
            return;

        UUID playerId = player.getUniqueId();

        // Ignore if the player is teleported
        if (PlayerCacheManager.isTeleporting(playerId)) {
            PlayerCacheManager.removeTeleporting(playerId);
            return;
        }

        Boolean isUnderProtection = PlayerCacheManager.isProtected(playerId);
        if (isUnderProtection != null && !isUnderProtection) {
            // Protection has expired, return
            return;
        }

        IWorldGuardHandler wgHandler = SpawnProtection.instance.getWorldGuardHandler();
        if (!wgHandler.isInProtectedZone(event.getFrom()) || wgHandler.isInProtectedZone(event.getTo()))
            return;

        // Apply spawn protection for x seconds
        long milisec = plugin.config().protectionDuration * 1000L;
        long currentTime = System.currentTimeMillis();
        PlayerCacheManager.setProtection(player.getUniqueId(), currentTime + milisec);
        if (isUnderProtection != null) // Prevent spamming the message
            return;
        chatService.sendLocalizedMsg(player, "player-protected", MapUtil.of("time", TimeUtil.formatDate(player, milisec, translator)));
    }

    /**
     * Marks a player as teleporting so the resulting movement event is ignored.
     *
     * @param event The PlayerTeleportEvent triggered when a player teleports.
     */
    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        PlayerCacheManager.addTeleporting(event.getPlayer().getUniqueId());
    }

    /**
     * Handles the EntityDamageByEntityEvent to enforce spawn protection during PvP interactions.
     * <p>
     * Prevents protected players from taking damage, prevents protected players from damaging
     * others, and resolves projectile shooters so arrows and similar projectiles follow the same
     * rules. The involved players are notified when an attack is blocked.
     * </p>
     *
     * @param event The EntityDamageByEntityEvent triggered when an entity damages another entity.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerEntityDamage(EntityDamageByEntityEvent event) {
        // Exit if the event is already canceled
        if (event.isCancelled())
            return;

        // Exit if the damaged entity is not a player
        if (!(event.getEntity() instanceof Player))
        {
            if (!(event.getDamager() instanceof Player))
                return;
            Player damager = (Player)event.getDamager();

            Boolean isProtected = PlayerCacheManager.isProtected(damager.getUniqueId());
            if (isProtected == null)
                return;

            if (!isProtected) {
                PlayerCacheManager.removeProtection(damager.getUniqueId());
                return;
            }
            // Cancel the event to prevent damage
            event.setCancelled(true);
            return;
        }
        Player player = (Player)event.getEntity();

        // Check if the damaged player is under protection
        Boolean isProtected = PlayerCacheManager.isProtected(player.getUniqueId());

        // Handle non-player damagers
        Player damager = null;
        if (event.getDamager() instanceof Player) {
            damager = (Player)event.getDamager();
        }
        else if (event.getDamager() instanceof Projectile) {
            Projectile projectile = (Projectile)event.getDamager();
            if (projectile.getShooter() instanceof Player) {
                damager = (Player) projectile.getShooter();
            }
        }

        if (damager == null) {
            // Remove protection if it has expired
            if (isProtected == null)
                return;

            if (!isProtected) {
                PlayerCacheManager.removeProtection(player.getUniqueId());
                return;
            }
            // Cancel the event to prevent damage
            event.setCancelled(true);
            return;
        }

        // Exit if the damager is the same as the damaged player
        if (damager.equals(player))
            return;

        // Check if the damager is under protection
        Boolean isDamagerProtected = PlayerCacheManager.isProtected(damager.getUniqueId());
        if (isDamagerProtected != null && isDamagerProtected) {
            // Notify the damager that they are protected and cancel the event
            chatService.sendLocalizedMsg(damager, "you-are-protected");
            event.setCancelled(true);
            return;
        }

        if (isProtected == null)
            return;

        // Remove protection from the damaged player if it has expired
        if (!isProtected) {
            PlayerCacheManager.removeProtection(player.getUniqueId());
            return;
        }

        // Cancel the event to prevent damage to the protected player
        event.setCancelled(true);

        // Notify the damager that the target is protected
        chatService.sendLocalizedMsg(damager, "target-protected", MapUtil.of("player", player.getName()));
    }

    /**
     * Clears cached protection and teleport state when a player leaves the server.
     *
     * @param event The PlayerQuitEvent triggered when a player leaves the server.
     */
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        PlayerCacheManager.removeProtection(uuid);
        PlayerCacheManager.removeTeleporting(uuid);
    }
}