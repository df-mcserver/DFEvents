package uk.co.nikodem.dFEvents.Chegg.GUI;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;

public interface CheggGui {
    public void onOpen(InventoryOpenEvent event, Player plr);
    public void onClose(InventoryCloseEvent event, Player plr);
    public void onClick(InventoryClickEvent event, Player plr);
    public void open(Player plr);

    public String getName();
}
