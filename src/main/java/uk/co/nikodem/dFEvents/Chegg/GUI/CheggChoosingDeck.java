package uk.co.nikodem.dFEvents.Chegg.GUI;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitScheduler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import uk.co.nikodem.dFEvents.Chegg.Chegg;
import uk.co.nikodem.dFEvents.Chegg.Data.*;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.*;
import uk.co.nikodem.dFEvents.Chegg.Data.Hotbars.CheggHotbar;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.CheggPlayer;
import uk.co.nikodem.dFEvents.DFEvents;

public class CheggChoosingDeck implements InventoryHolder, CheggGui {
    private final Inventory inv;
    private final int size = 27;

    public CheggChoosingDeck() {
        this.inv = DFEvents.plugin.getServer().createInventory(this, size);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inv;
    }

    @Override
    public void onOpen(InventoryOpenEvent event, Player plr) {
        fill();
        populateEggs();
    }

    @Override
    public void onClose(InventoryCloseEvent event, Player plr) {
        CheggPlayer cheggPlayer = Chegg.getCheggPlayer(plr);

        if (cheggPlayer != null) {
            if (cheggPlayer.getDeck().size() < Chegg.DECK_SIZE) {
                BukkitScheduler scheduler = Bukkit.getScheduler();
                scheduler.runTaskLater(DFEvents.plugin, () -> {open(plr);}, 5L);
            } else if (cheggPlayer.getDeck().size() == Chegg.DECK_SIZE) {
                CheggGame game = cheggPlayer.getGame();
                if (game != null) {
                    cheggPlayer.setHasChosenDeck();
                    cheggPlayer.getGame().getDeckUpdate(cheggPlayer);

                    if (cheggPlayer.getGame().getGameState() == GameState.CreatingDeck) {
                        cheggPlayer.setHotbar(CheggHotbar.NotYourTurn);
                    }
                }
            }
        }
    }

    @Override
    public void onClick(InventoryClickEvent event, Player plr) {
        CheggPlayer cheggPlayer = Chegg.getCheggPlayer(plr);
        ItemStack clicked = event.getCurrentItem();

        Inventory clickedInv = event.getClickedInventory();

        if (clickedInv == null) return;

        if (clickedInv.getHolder(false) instanceof CheggChoosingDeck) {
            // this inv
            if (cheggPlayer != null) {
                CheggMinion minion = getCheggMinion(clicked);
                if (minion != null) {
                    if (cheggPlayer.getDeck().size() < Chegg.DECK_SIZE) {
                        cheggPlayer.addToDeck(minion);
                        plr.playSound(plr, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5F, 1F);

                        renderDeck(cheggPlayer);
                    }
                }
            }
        } else {
            // plr inv
            if (cheggPlayer != null) {
                if (event.getSlot()-9 < cheggPlayer.getDeck().size()) {
                    cheggPlayer.removeFromDeck(event.getSlot()-9);
                    plr.playSound(plr, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5F, 1F);

                    renderDeck(cheggPlayer);
                }
            }
        }
    }

    @Nullable
    public CheggMinion getCheggMinion(ItemStack item) {
        CheggMinion[] minions;
        if (CheggMinion.availableMinions == null) {
            CheggMinion.createAvailableMinions();
        }
        minions = CheggMinion.availableMinions;
        for (CheggMinion m : minions) {
            if (item != null) {
                if (m.getIcon() == item.getType()) {
                    return m;
                }
            }
        }
        return null;
    }

    public void renderDeck(CheggPlayer cheggPlayer) {
        Player plr = cheggPlayer.getPlayer();
        plr.getInventory().clear();

        int i = 0;
        for (CheggMinion minion : cheggPlayer.getDeck()) {
            plr.getInventory().setItem(i+9, minion.toItem());
            i++;
        }
    }

    public void fill() {
        CheggItem blank = CheggItem.blank;
        for (int i = 0; i < size; i++) {
            inv.setItem(i, blank.toItem());
        }
    }

    public void populateEggs() {
        CheggMinion[] minions;
        if (CheggMinion.availableMinions == null) {
            CheggMinion.createAvailableMinions();
        }
        minions = CheggMinion.availableMinions;
        for (int i = 0; i < size-9; i++) {
            CheggMinion minion = null;

            if (i < minions.length) {
                minion = minions[i];
            }

            if (minion == null) {
                inv.setItem(i, null);
            } else {
                inv.setItem(i, minion.toItem());
            }
        }
    }

    @Override
    public void open(Player plr) {
        plr.openInventory(inv);
    }

    @Override
    public String getName() {
        return "Choosing Deck";
    }
}
