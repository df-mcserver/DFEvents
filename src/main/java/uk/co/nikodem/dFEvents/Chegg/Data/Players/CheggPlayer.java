package uk.co.nikodem.dFEvents.Chegg.Data.Players;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Hotbars.CheggHotbar;
import uk.co.nikodem.dFEvents.Chegg.GUI.CheggGui;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public interface CheggPlayer {
    void savePlayerInventory();
    void loadPlayerInventory();
    void addToGame(CheggGame game);
    void removeFromGame(CheggGame game);
    void openGui(CheggGui gui);
    void teleport(Location location);
    void setupBossBar();
    void updateBossBar();

    @Nullable
    CheggGame getGame();
    Integer getMana();
    UUID getUniqueId();
    Player getPlayer();
    Boolean inGame();
    String getName();
    Boolean getForfeited();
    Boolean getHasChosenDeck();
    List<CheggMinion> getDeck();
    List<CheggMinion> getHand();

    void useMana(Integer amount);
    void incrementMana();
    void setHotbar(CheggHotbar hotbar);
    void turnStarted();
    void setForfeited();
    void setHasChosenDeck();
    void setDeck(List<CheggMinion> deck);
    void addToDeck(CheggMinion... minions);
    void setHand(List<CheggMinion> hand);
    void addToHand(CheggMinion... minions);
    void removeFromDeck(CheggMinion minion);
    void removeFromDeck(int index);
    void removeFromHand(CheggMinion minion);
    void removeFromHand(int index);

    void sendMessage(String... message);
}
