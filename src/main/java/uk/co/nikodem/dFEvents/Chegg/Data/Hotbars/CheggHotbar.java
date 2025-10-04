package uk.co.nikodem.dFEvents.Chegg.Data.Hotbars;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggItem;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.RealCheggPlayer;

public interface CheggHotbar {

    CheggHotbar Blank = new Blank();
    CheggHotbar NotYourTurn = new NotYourTurn();
    CheggHotbar CommandingMinion = new CommandingMinion();
    CheggHotbar TurnBase = new TurnBase();
    CheggHotbar VillagerPlace = new VillagerPlace();

    /**
     * Load the hotbar to a player
     * @param plr the player to load the hotbar to
     */
    void applyToPlayer(RealCheggPlayer plr);

    /**
     * Get the name of the hotbar
     */
    String getName();

    /**
     * Function called when the item selected is changed and this hotbar is enabled.
     */
    default void onMoveSelection(RealCheggPlayer plr, int newSlot) {
        // nothing, used for overwrite
    }

    /**
     * Function called when the item selected is used and this hotbar is enabled.
     */
    default void onInteract(RealCheggPlayer plr, Location point) {
        // nothing, used for overwrite
    }

    /**
     * Function called when this hotbar is disabled.
     */
    default void unapplyFromPlayer(RealCheggPlayer plr) {
        // nothing, used for overwrite
    }

    default void setSelected(Player plr, int i) {
        plr.getInventory().setHeldItemSlot(i);
    }
    default void setSelected(RealCheggPlayer plr, int i) {
        setSelected(plr.getPlayer(), i);
    }

    default void clearInventory(Player plr) {
        plr.getInventory().clear();
    }
    default void clearInventory(RealCheggPlayer plr) {
        clearInventory(plr.getPlayer());
    }

    default void setBase(RealCheggPlayer plr, CheggHotbar hotbar) {
        hotbar.applyToPlayer(plr);
    }

    default void setHotbarItem1(Player plr, ItemStack item) {
        plr.getInventory().setItem(0, item);
    }
    default void setHotbarItem1(Player plr, CheggMinion minion) {
        plr.getInventory().setItem(0, minion.toItem());
    }
    default void setHotbarItem1(Player plr, CheggItem item) {
        plr.getInventory().setItem(0, item.toItem());
    }

    default void setHotbarItem2(Player plr, ItemStack item) {
        plr.getInventory().setItem(1, item);
    }
    default void setHotbarItem2(Player plr, CheggMinion minion) {
        plr.getInventory().setItem(1, minion.toItem());
    }
    default void setHotbarItem2(Player plr, CheggItem item) {
        plr.getInventory().setItem(1, item.toItem());
    }

    default void setHotbarItem3(Player plr, ItemStack item) {
        plr.getInventory().setItem(2, item);
    }
    default void setHotbarItem3(Player plr, CheggMinion minion) {
        plr.getInventory().setItem(2, minion.toItem());
    }
    default void setHotbarItem3(Player plr, CheggItem item) {
        plr.getInventory().setItem(2, item.toItem());
    }

    default void setHotbarItem4(Player plr, ItemStack item) {
        plr.getInventory().setItem(3, item);
    }
    default void setHotbarItem4(Player plr, CheggMinion minion) {
        plr.getInventory().setItem(3, minion.toItem());
    }
    default void setHotbarItem4(Player plr, CheggItem item) {
        plr.getInventory().setItem(3, item.toItem());
    }

    default void setHotbarItem5(Player plr, ItemStack item) {
        plr.getInventory().setItem(4, item);
    }
    default void setHotbarItem5(Player plr, CheggMinion minion) {
        plr.getInventory().setItem(4, minion.toItem());
    }
    default void setHotbarItem5(Player plr, CheggItem item) {
        plr.getInventory().setItem(4, item.toItem());
    }

    default void setHotbarItem6(Player plr, ItemStack item) {
        plr.getInventory().setItem(5, item);
    }
    default void setHotbarItem6(Player plr, CheggMinion minion) {
        plr.getInventory().setItem(5, minion.toItem());
    }
    default void setHotbarItem6(Player plr, CheggItem item) {
        plr.getInventory().setItem(5, item.toItem());
    }

    default void setHotbarItem7(Player plr, ItemStack item) {
        plr.getInventory().setItem(6, item);
    }
    default void setHotbarItem7(Player plr, CheggMinion minion) {
        plr.getInventory().setItem(6, minion.toItem());
    }
    default void setHotbarItem7(Player plr, CheggItem item) {
        plr.getInventory().setItem(6, item.toItem());
    }

    default void setHotbarItem8(Player plr, ItemStack item) {
        plr.getInventory().setItem(7, item);
    }
    default void setHotbarItem8(Player plr, CheggMinion minion) {
        plr.getInventory().setItem(7, minion.toItem());
    }
    default void setHotbarItem8(Player plr, CheggItem item) {
        plr.getInventory().setItem(7, item.toItem());
    }

    default void setHotbarItem9(Player plr, ItemStack item) {
        plr.getInventory().setItem(8, item);
    }
    default void setHotbarItem9(Player plr, CheggMinion minion) {
        plr.getInventory().setItem(8, minion.toItem());
    }
    default void setHotbarItem9(Player plr, CheggItem item) {
        plr.getInventory().setItem(8, item.toItem());
    }

    default void setHotbarItem1(RealCheggPlayer plr, ItemStack item) {
        plr.getPlayer().getInventory().setItem(0, item);
    }
    default void setHotbarItem1(RealCheggPlayer plr, CheggMinion minion) {
        plr.getPlayer().getInventory().setItem(0, minion.toItem());
    }
    default void setHotbarItem1(RealCheggPlayer plr, CheggItem item) {
        plr.getPlayer().getInventory().setItem(0, item.toItem());
    }

    default void setHotbarItem2(RealCheggPlayer plr, ItemStack item) {
        plr.getPlayer().getInventory().setItem(1, item);
    }
    default void setHotbarItem2(RealCheggPlayer plr, CheggMinion minion) {
        plr.getPlayer().getInventory().setItem(1, minion.toItem());
    }
    default void setHotbarItem2(RealCheggPlayer plr, CheggItem item) {
        plr.getPlayer().getInventory().setItem(1, item.toItem());
    }

    default void setHotbarItem3(RealCheggPlayer plr, ItemStack item) {
        plr.getPlayer().getInventory().setItem(2, item);
    }
    default void setHotbarItem3(RealCheggPlayer plr, CheggMinion minion) {
        plr.getPlayer().getInventory().setItem(2, minion.toItem());
    }
    default void setHotbarItem3(RealCheggPlayer plr, CheggItem item) {
        plr.getPlayer().getInventory().setItem(2, item.toItem());
    }

    default void setHotbarItem4(RealCheggPlayer plr, ItemStack item) {
        plr.getPlayer().getInventory().setItem(3, item);
    }
    default void setHotbarItem4(RealCheggPlayer plr, CheggMinion minion) {
        plr.getPlayer().getInventory().setItem(3, minion.toItem());
    }
    default void setHotbarItem4(RealCheggPlayer plr, CheggItem item) {
        plr.getPlayer().getInventory().setItem(3, item.toItem());
    }

    default void setHotbarItem5(RealCheggPlayer plr, ItemStack item) {
        plr.getPlayer().getInventory().setItem(4, item);
    }
    default void setHotbarItem5(RealCheggPlayer plr, CheggMinion minion) {
        plr.getPlayer().getInventory().setItem(4, minion.toItem());
    }
    default void setHotbarItem5(RealCheggPlayer plr, CheggItem item) {
        plr.getPlayer().getInventory().setItem(4, item.toItem());
    }

    default void setHotbarItem6(RealCheggPlayer plr, ItemStack item) {
        plr.getPlayer().getInventory().setItem(5, item);
    }
    default void setHotbarItem6(RealCheggPlayer plr, CheggMinion minion) {
        plr.getPlayer().getInventory().setItem(5, minion.toItem());
    }
    default void setHotbarItem6(RealCheggPlayer plr, CheggItem item) {
        plr.getPlayer().getInventory().setItem(5, item.toItem());
    }

    default void setHotbarItem7(RealCheggPlayer plr, ItemStack item) {
        plr.getPlayer().getInventory().setItem(6, item);
    }
    default void setHotbarItem7(RealCheggPlayer plr, CheggMinion minion) {
        plr.getPlayer().getInventory().setItem(6, minion.toItem());
    }
    default void setHotbarItem7(RealCheggPlayer plr, CheggItem item) {
        plr.getPlayer().getInventory().setItem(6, item.toItem());
    }

    default void setHotbarItem8(RealCheggPlayer plr, ItemStack item) {
        plr.getPlayer().getInventory().setItem(7, item);
    }
    default void setHotbarItem8(RealCheggPlayer plr, CheggMinion minion) {
        plr.getPlayer().getInventory().setItem(7, minion.toItem());
    }
    default void setHotbarItem8(RealCheggPlayer plr, CheggItem item) {
        plr.getPlayer().getInventory().setItem(7, item.toItem());
    }

    default void setHotbarItem9(RealCheggPlayer plr, ItemStack item) {
        plr.getPlayer().getInventory().setItem(8, item);
    }
    default void setHotbarItem9(RealCheggPlayer plr, CheggMinion minion) {
        plr.getPlayer().getInventory().setItem(8, minion.toItem());
    }
    default void setHotbarItem9(RealCheggPlayer plr, CheggItem item) {
        plr.getPlayer().getInventory().setItem(8, item.toItem());
    }
}
