package uk.co.nikodem.dFEvents.Events;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.RealCheggPlayer;

public class CheggPlayerEvents implements Listener {
    @EventHandler
    public void PlayerDropItem(PlayerDropItemEvent event) {
        RealCheggPlayer.CheggPlayerDrop(event);
    }

    @EventHandler
    public void PlayerEventHit(EntityDamageByEntityEvent event) {
        RealCheggPlayer.CheggPlayerEntityHit(event);
    }

    @EventHandler
    public void PlayerHunger(FoodLevelChangeEvent event) {
        RealCheggPlayer.CheggPlayerHunger(event);
    }

    @EventHandler
    public void PlayerInteract(PlayerInteractEvent event) {
        RealCheggPlayer.CheggPlayerInteract(event);
    }

    @EventHandler
    public void PlayerInteractEntity(PlayerInteractEntityEvent event) {
        RealCheggPlayer.CheggPlayerInteractEntity(event);
    }

    @EventHandler
    public void PlayerJoin(PlayerJoinEvent event) {
        RealCheggPlayer.CheggPlayerJoin(event);
    }

    @EventHandler
    public void PlayerLeave(PlayerQuitEvent event) {
        RealCheggPlayer.CheggPlayerLeave(event);
    }

    @EventHandler
    public void PlayerPickup(EntityPickupItemEvent event) {
        RealCheggPlayer.CheggPlayerPickup(event);
    }

    @EventHandler
    public void PlayerTargetted(EntityTargetEvent event) {
        RealCheggPlayer.CheggPlayerTargetted(event);
    }

    @EventHandler
    public void PlayerHangingBreakByPlayer(HangingBreakByEntityEvent event) {
        RealCheggPlayer.CheggPlayerHangingBreakByPlayer(event);
    }

    @EventHandler
    public void PlayerDamaged(EntityDamageEvent event) {
        RealCheggPlayer.CheggPlayerDamaged(event);
    }

    @EventHandler
    public void PlayerDamagedByEntity(EntityDamageByEntityEvent event) {
        RealCheggPlayer.CheggPlayerDamagedByEntity(event);
    }

    @EventHandler
    public void PlayerMove(PlayerMoveEvent event) {
        RealCheggPlayer.CheggPlayerMove(event);
    }

    @EventHandler
    public void PlayerClickInventory(InventoryInteractEvent event) {
        RealCheggPlayer.CheggPlayerInteractInventory(event);
    }

    @EventHandler
    public void PlayerClickInventory(InventoryClickEvent event) {
        RealCheggPlayer.CheggPlayerClickInventory(event);
    }

    @EventHandler
    public void PlayerSwapHands(PlayerSwapHandItemsEvent event) {
        RealCheggPlayer.CheggPlayerSwapHands(event);
    }

    @EventHandler
    public void PlayerCloseInventory(InventoryCloseEvent event) {
        RealCheggPlayer.CheggPlayerCloseInventory(event);
    }

    @EventHandler
    public void PlayerOpenInventory(InventoryOpenEvent event) {
        RealCheggPlayer.CheggPlayerOpenInventory(event);
    }

    @EventHandler
    public void PlayerItemHeld(PlayerItemHeldEvent event) {
        RealCheggPlayer.CheggPlayerChangedMainHand(event);
    }
}
