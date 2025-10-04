package uk.co.nikodem.dFEvents.Chegg.Data.Players;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;
import uk.co.nikodem.dFEvents.Chegg.Chegg;
import uk.co.nikodem.dFEvents.Chegg.Data.*;
import uk.co.nikodem.dFEvents.Chegg.Data.Hotbars.CheggHotbar;
import uk.co.nikodem.dFEvents.Chegg.GUI.CheggGui;
import uk.co.nikodem.dFEvents.DFEvents;

import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.*;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class AICheggPlayer implements CheggPlayer {
    private Boolean inGame;
    private CheggGame game;
    private final UUID uuid;
    private final String name;

    private Boolean hasChosenDeck = false;
    private Boolean forfeited = false;
    private Integer mana = 0;

    private List<CheggMinion> deck;
    private List<CheggMinion> hand;

    public AICheggPlayer() {
        this.inGame = false;
        this.uuid = UUID.randomUUID();

        String[] first = {
                "Acacia",
                "Oak",
                "Spruce",
                "Toxic",
                "Insane",
                "Medieval",
                "Grimy",
                "Clear",
                "Rusty",
                "Befriended",
                "Jumpy",
                "Ecstatic",
                "WaxedLightlyWeathered"
        };

        String[] last = {
                "Sapling",
                "Acorn",
                "Knife",
                "Button",
                "Cake",
                "Chair",
                "Nail",
                "Bandage",
                "Machinery",
                "Cat",
                "Dog",
                "Ferret",
                "Kangaroo",
                "CutCopperStairs"
        };

        int random1 = (int)(Math.random() * first.length);
        int random2 = (int)(Math.random() * last.length);

        name = first[random1]+last[random2]+random1+random2;
    }

    @Override
    public void savePlayerInventory() {
        // leave empty
        // ai has no inventory
    }

    @Override
    public void loadPlayerInventory() {
        // leave empty
        // ai has no inventory
    }

    @Override
    public void addToGame(CheggGame game) {
        this.game = game;
        this.inGame = true;
        this.deck = new ArrayList<>();
        this.forfeited = false;
        this.hasChosenDeck = false;
    }

    @Override
    public void removeFromGame(CheggGame game) {
        if (this.game == game) {
            this.game = null;
            this.inGame = false;
            this.deck = null;
            this.forfeited = false;
            this.hasChosenDeck = false;
            Chegg.unregisterPlayer(this);
            System.gc();
        }
    }

    @Override
    public void teleport(Location location) {
        // ignore
    }

    @Override
    public void setupBossBar() {
        // ignore
    }

    @Override
    public void updateBossBar() {
        // ignore
    }

    @Override
    public Player getPlayer() {
        return null;
    }

    @Override
    public Boolean inGame() {
        return this.inGame;
    }

    @Nullable @Override
    public CheggGame getGame() {
        return this.game;
    }

    @Override
    public Integer getMana() {
        return this.mana;
    }

    @Override
    public UUID getUniqueId() {
        return this.uuid;
    }

    @Override
    public List<CheggMinion> getDeck() {
        return this.deck;
    }

    @Override
    public List<CheggMinion> getHand() {
        return this.hand;
    }

    @Override
    public Boolean getHasChosenDeck() {
        return this.hasChosenDeck;
    }

    @Override
    public void setHasChosenDeck() {
        this.hasChosenDeck = true;
    }

    @Override
    public void setDeck(List<CheggMinion> deck) {
        this.deck = deck;
    }

    @Override
    public void addToDeck(CheggMinion... minions) {
        this.deck.addAll(Arrays.asList(minions));
    }

    @Override
    public void setHand(List<CheggMinion> hand) {
        this.hand = hand;
    }

    @Override
    public void addToHand(CheggMinion... minions) {
        this.hand.addAll(Arrays.asList(minions));
    }

    @Override
    public void removeFromDeck(CheggMinion minion) {
        this.deck.remove(minion);
    }

    @Override
    public void removeFromDeck(int index) {
        this.deck.remove(index);
    }

    @Override
    public void removeFromHand(CheggMinion minion) {
        this.hand.remove(minion);
    }

    @Override
    public void removeFromHand(int index) {
        this.hand.remove(index);
    }

    @Override
    public void useMana(Integer amount) {
        if (amount == null || amount < 0) return;
        mana -= amount;
        if (mana < 0) mana = 0;
    }

    @Override
    public void incrementMana() {
        mana += 1;
    }

    @Override
    public void setHotbar(CheggHotbar hotbar) {

    }

    @Override
    public void turnStarted() {
        CheggGame game = getGame();
        if (game == null) return;
        if (!game.isTurn(this)) return;

        BukkitScheduler scheduler = Bukkit.getScheduler();

        long time = (long)(int)(Math.random() * 10) + 20L;

        scheduler.runTaskLater(DFEvents.plugin, () -> {
            if (game.getGameState() == GameState.PlacingVillagers) {
                placeVillager(game);
            }
        }, time);
    }

    public void placeVillager(CheggGame game) {
        Location hit = null;
        int tries = 50;
        boolean success = false;

        List<Location> points = new ArrayList<>();

        for (int ii = 0; ii < 2; ii++) {
            for (int i = 0; i < Chegg.BOARD_HEIGHT; i++) {
                Location point = game.getTurnIsFirst() ? game.getPlayer1Start().clone().add(ii, 0, i)
                        : game.getPlayer2Start().clone().add(ii, 0, i);

                if (game.getMinionAtLocation(point) == null) {
                    points.add(point);
                }
            }
        }

        if (!points.isEmpty()) {
            while (hit == null || tries > 0) {
                int rand = (int)(Math.random() * points.size());
                Location point = points.get(rand);

                tries--;

                if (game.getMinionAtLocation(point) != null) {
                    // minion exists
                    // for now skip
                    continue;
                } else {
                    // no minion
                    hit = point;
                    success = true;
                }
            }
        }

        if (success) {
            PlacingResult res = game.attemptPlaceMinion(this, CheggMinion.Villager, hit);

            if (res == PlacingResult.Successful) {
                game.endTurn(this);
            } else {
                setForfeited();
                game.endTurn(this);
            }
        } else {
            setForfeited();
            game.endTurn(this);
        }
    }

    public void createDeck() {
        CheggMinion[] minions;
        if (CheggMinion.availableMinions == null) {
            CheggMinion.createAvailableMinions();
        }
        minions = CheggMinion.availableMinions;
        for (int i = 0; i < Chegg.DECK_SIZE; i++) {
            int index = (int)(Math.random() * minions.length);
            deck.add(minions[index]);
        }
    }

    @Override
    public void setForfeited() {
        this.forfeited = true;
    }

    @Override
    public void sendMessage(String... message) {
        // ignore
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Boolean getForfeited() {
        return this.forfeited;
    }

    @Override
    public void openGui(CheggGui gui) {
        // ignore menu, send immediately

        if (getGame() != null) {
            this.createDeck();
            this.setHasChosenDeck();
            this.getGame().getDeckUpdate(this);
        }
    }
}
