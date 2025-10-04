package uk.co.nikodem.dFEvents.Chegg.Data.Players;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.RayTraceResult;
import uk.co.nikodem.dFEvents.Chegg.Chegg;
import uk.co.nikodem.dFEvents.Chegg.Data.*;
import uk.co.nikodem.dFEvents.Chegg.Data.Hotbars.CheggHotbar;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.QueriedMovementResult;
import uk.co.nikodem.dFEvents.Chegg.GUI.CheggGui;

import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.*;

import javax.annotation.Nullable;
import java.util.*;

public class RealCheggPlayer implements CheggPlayer {
    private final Player plr;
    private final UUID uuid;

    private Boolean inGame;
    private CheggGame game;
    private Boolean hasChosenDeck = false;
    private Boolean forfeited = false;

    private Location selectedMinion;
    private Boolean lastWasMinion = false;
    private Location lastLooked;
    private List<Block> lastChanged;

    private BossBar manaBar;

    private Integer mana = 0;

    private ItemStack[] oldInv;

    private List<CheggMinion> deck;
    private List<CheggMinion> hand;

    private CheggHotbar selectedHotbar;
    private QueriedMovementResult movementResult;

    public RealCheggPlayer(Player plr) {
        this.plr = plr;
        this.inGame = false;
        this.uuid = plr.getUniqueId();
    }

    @Override
    public void savePlayerInventory() {
        Player plr = this.getPlayer();
        PlayerInventory pinv = plr.getInventory();

        oldInv = pinv.getContents();
    }

    @Override
    public void loadPlayerInventory() {
        Player plr = this.getPlayer();
        PlayerInventory pinv = plr.getInventory();

        pinv.setContents(oldInv);

        setSelectedHotbar(null);
    }

    @Override
    public void addToGame(CheggGame game) {
        this.game = game;
        this.inGame = true;
        this.deck = new ArrayList<>();
        this.hand = new ArrayList<>();
        this.forfeited = false;
        this.hasChosenDeck = false;
        this.lastLooked = null;
        this.lastChanged = null;
        this.selectedMinion = null;
        this.lastWasMinion = false;
        this.manaBar = null;
        this.selectedHotbar = null;
        this.movementResult = null;
        this.mana = 0;

        setupBossBar();

        Player plr = this.getPlayer();

        plr.sendMessage("Game begun!");

        savePlayerInventory();

        setHotbar(CheggHotbar.Blank);
    }

    @Override
    public void removeFromGame(CheggGame game) {
        if (this.game == game) {
            this.game = null;
            this.inGame = false;
            this.deck = null;
            this.hand = null;
            this.forfeited = false;
            this.hasChosenDeck = false;
            this.lastLooked = null;
            this.lastChanged = null;
            this.selectedMinion = null;
            this.lastWasMinion = false;
            this.manaBar.removeAll();
            this.manaBar = null;
            this.movementResult = null;
            this.mana = 0;

            getPlayer().sendMessage("Game ended!");

            getPlayer().closeInventory();

            loadPlayerInventory();
        }
    }

    @Override
    public void teleport(Location location) {
        getPlayer().teleport(location);
    }

    @Override
    public void setupBossBar() {
        if (this.manaBar == null) {
            manaBar = Bukkit.createBossBar("Mana", BarColor.BLUE, BarStyle.SEGMENTED_6);
        }
        manaBar.addPlayer(this.getPlayer());
        manaBar.setVisible(true);
        updateBossBar();
    }

    @Override
    public void updateBossBar() {
        manaBar.setProgress((double) this.getMana() / Chegg.MAX_MANA);
        manaBar.setTitle("Mana ("+getMana().toString()+")");
    }

    @Override
    public Player getPlayer() {
        return this.plr;
    }

    @Override
    public Boolean inGame() {
        return this.inGame;
    }

    @Override
    public String getName() {
        return plr.getName();
    }

    @Override
    public Boolean getForfeited() {
        return this.forfeited;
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
        updateBossBar();
    }

    @Override
    public void incrementMana() {
        if (mana >= Chegg.MAX_MANA) return;
        mana += 1;
        updateBossBar();
    }

    @Override
    public void setHotbar(CheggHotbar hotbar) {
        if (this.selectedHotbar != null) {
            selectedHotbar.unapplyFromPlayer(this);
        }
        this.selectedHotbar = hotbar;
        hotbar.applyToPlayer(this);
    }

    @Override
    public void setForfeited() {
        this.forfeited = true;
    }

    @Override
    public void turnStarted() {
        if (game == null) return;
        sendMessage("Your turn has started!");
        if (game.getGameState() == GameState.PlacingVillagers) {
            setHotbar(CheggHotbar.VillagerPlace);
            sendMessage("Place your villager!");
        } else if (game.getGameState() == GameState.MainLoop) {
            setHotbar(CheggHotbar.TurnBase);
        } else {
            setHotbar(CheggHotbar.Blank);
        }
    }

    @Override
    public void openGui(CheggGui gui) {
        gui.open(getPlayer());
    }

    @Override
    public void sendMessage(String... message) {
        getPlayer().sendMessage(message);
    }

    public void setLastLooked(Location loc) {
        this.lastLooked = loc;
    }

    public Location getLastLooked() {
        return this.lastLooked;
    }

    public void setLastChanged(List<Block> blocks) {
        this.lastChanged = blocks;
    }

    public List<Block> getLastChanged() {
        return this.lastChanged;
    }

    public void setSelectedMinion(Location loc) {
        this.selectedMinion = loc;
    }

    public Location getSelectedMinion() {
        return this.selectedMinion;
    }

    public void setSelectedHotbar(CheggHotbar hotbar) {
        this.selectedHotbar = hotbar;
    }

    public CheggHotbar getSelectedHotbar() {
        return this.selectedHotbar;
    }

    public void setLastWasMinion(boolean bool) {
        this.lastWasMinion = bool;
    }

    public Boolean getLastWasMinion() {
        return this.lastWasMinion;
    }

    public void setMovementResult(QueriedMovementResult res) {
        this.movementResult = res;
    }

    public QueriedMovementResult getMovementResult() {
        return this.movementResult;
    }

    public static void CheggMinionClicked(RealCheggPlayer realCheggPlayer, Location point) {
        CheggGame game = realCheggPlayer.getGame();
        if (game == null) return;
        if (realCheggPlayer.getSelectedMinion() == null && realCheggPlayer.getLastWasMinion()) {
            CheggPlacedMinion placedMinion = game.getMinionAtLocation(realCheggPlayer.getLastLooked());
            if (placedMinion == null) return;
            realCheggPlayer.setSelectedMinion(realCheggPlayer.getLastLooked()); // now selected minion
            realCheggPlayer.setMovementResult(placedMinion.queryMovementResult(placedMinion, game, placedMinion.getLocation()));
            realCheggPlayer.setHotbar(CheggHotbar.CommandingMinion);
            realCheggPlayer.getLastLooked().getBlock().setType(Chegg.SELECTED_MINION);
        } else {
            if (realCheggPlayer.getSelectedHotbar() != null) {
                realCheggPlayer.getSelectedHotbar().onInteract(realCheggPlayer, point);
            }
        }
    }

    public static void CheggMinionSelectHand(RealCheggPlayer realCheggPlayer, int newSlot) {
        CheggGame game = realCheggPlayer.getGame();
        if (game == null) return;
        if (realCheggPlayer.getSelectedMinion() == null) return;

        PlayerInventory inv = realCheggPlayer.getPlayer().getInventory();

        List<Block> blocks = realCheggPlayer.getLastChanged();
        if (blocks != null) {
            for (Block b : blocks) {
                game.setBlockBackToOriginal(b);
            }
        }

        if (realCheggPlayer.getSelectedHotbar() != null) {
            realCheggPlayer.getSelectedHotbar().onMoveSelection(realCheggPlayer, newSlot);
        }
    }

    public static void CheggMinionSelectHand(RealCheggPlayer realCheggPlayer) {
        CheggMinionSelectHand(realCheggPlayer, realCheggPlayer.getPlayer().getInventory().getHeldItemSlot());
    }

    public static void CheggPlayerJoin(PlayerJoinEvent event) {
        CheggPlayer plr = new RealCheggPlayer(event.getPlayer());
        Chegg.registerPlayer(plr);
    }

    public static void CheggPlayerLeave(PlayerQuitEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer(event.getPlayer());
        if (plr != null) {
            Chegg.unregisterPlayer(plr);
        }
    }

    public static void CheggPlayerInteractEntity(PlayerInteractEntityEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer(event.getPlayer());

        if (plr != null) {
            Cancellable c = (Cancellable) event;
            if (plr.inGame()) c.setCancelled(true);

            if (event.getRightClicked().getType() == EntityType.ITEM_FRAME
            || event.getRightClicked().getType() == EntityType.GLOW_ITEM_FRAME) {
                if (plr instanceof RealCheggPlayer realCheggPlayer) {
                    CheggMinionClicked(realCheggPlayer, event.getRightClicked().getLocation());
                }
            }
        }
    }

    public static void CheggPlayerEntityHit(EntityDamageByEntityEvent event) {
        if (event.getDamager().getType() == EntityType.PLAYER
                || event.getEntity().getType() == EntityType.PLAYER) {
            if (event.getDamager() instanceof Player realPlr) {
                CheggPlayer plr = Chegg.getCheggPlayer(realPlr);

                if (plr != null) {
                    Cancellable c = (Cancellable) event;
                    if (plr.inGame()) c.setCancelled(true);

                    if (event.getEntity().getType() == EntityType.ITEM_FRAME
                            || event.getEntity().getType() == EntityType.GLOW_ITEM_FRAME) {
                        if (plr instanceof RealCheggPlayer realCheggPlayer) {
                            CheggMinionClicked(realCheggPlayer, event.getEntity().getLocation());
                        }
                    }
                }
            }
        }
    }

    public static void CheggPlayerHunger(FoodLevelChangeEvent event) {
        if (event.getEntity().getType() == EntityType.PLAYER) {
            if (event.getEntity() instanceof Player realPlr) {
                CheggPlayer plr = Chegg.getCheggPlayer(realPlr);

                if (plr != null) {
                    Cancellable c = (Cancellable) event;
                    if (plr.inGame()) c.setCancelled(true);
                }
            }
        }
    }

    public static void CheggPlayerDrop(PlayerDropItemEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer(event.getPlayer());

        if (plr != null) {
            Cancellable c = (Cancellable) event;
            if (plr.inGame()) c.setCancelled(true);
        }
    }

    public static void CheggPlayerHangingBreakByPlayer(HangingBreakByEntityEvent event) {
        if (event.getEntity().getType() == EntityType.PLAYER) {
            if (event.getEntity() instanceof Player realPlr) {
                CheggPlayer plr = Chegg.getCheggPlayer(realPlr);

                if (plr != null) {
                    Cancellable c = (Cancellable) event;
                    if (plr.inGame()) c.setCancelled(true);
                }
            }


        }
    }

    public static void CheggPlayerDamaged(EntityDamageEvent event) {
        if (event.getEntity().getType() == EntityType.PLAYER) {
            if (event.getEntity() instanceof Player realPlr) {
                CheggPlayer plr = Chegg.getCheggPlayer(realPlr);

                if (plr != null) {
                    Cancellable c = (Cancellable) event;
                    if (plr.inGame()) c.setCancelled(true);
                }
            }
        }
    }

    public static void CheggPlayerDamagedByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity().getType() == EntityType.PLAYER) {
            if (event.getEntity() instanceof Player realPlr) {
                CheggPlayer plr = Chegg.getCheggPlayer(realPlr);

                if (plr != null) {
                    Cancellable c = (Cancellable) event;
                    if (plr.inGame()) c.setCancelled(true);

                    if (event.getEntity().getType() == EntityType.ITEM_FRAME || event.getEntity().getType() == EntityType.GLOW_ITEM_FRAME) {
                        if (plr instanceof RealCheggPlayer realCheggPlayer) {
                            CheggMinionClicked(realCheggPlayer, event.getEntity().getLocation());
                        }
                    }
                }
            }
        }
    }

    public static void CheggPlayerPickup(EntityPickupItemEvent event) {
        if (event.getEntity().getType() == EntityType.PLAYER) {
            if (event.getEntity() instanceof Player realPlr) {
                CheggPlayer plr = Chegg.getCheggPlayer(realPlr);

                if (plr != null) {
                    Cancellable c = (Cancellable) event;
                    if (plr.inGame()) c.setCancelled(true);
                }
            }
        }
    }

    public static void CheggPlayerTargetted(EntityTargetEvent event) {
        if (event.getTarget() == null) return;
        if (event.getTarget().getType() == EntityType.PLAYER) {
            Player realPlr = (Player) event.getTarget();

            CheggPlayer plr = Chegg.getCheggPlayer(realPlr);

            if (plr != null) {
                Cancellable c = (Cancellable) event;
                if (plr.inGame()) c.setCancelled(true);
            }
        }
    }

    public static void CheggPlayerSwapHands(PlayerSwapHandItemsEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer(event.getPlayer());

        if (plr != null) {
            Cancellable c = (Cancellable) event;
            if (plr.inGame()) c.setCancelled(true);
        }
    }

    public static void CheggPlayerInteract(PlayerInteractEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer(event.getPlayer());
        if (plr != null) {
            Cancellable c = (Cancellable) event;
            if (plr.inGame()) c.setCancelled(true);
            if (c.isCancelled() && plr.inGame()) {
                Action a = event.getAction();
                ItemStack hand = plr.getPlayer().getInventory().getItemInMainHand();
                CheggGame game = plr.getGame();

                if (game == null) {
                    plr.getPlayer().sendMessage("Not in a game!");
                    return;
                }

                if (plr instanceof RealCheggPlayer realCheggPlayer) {
                    boolean hasCD = hand.getItemMeta() != null && hand.getItemMeta().hasCustomModelData();
                    if ((a == Action.LEFT_CLICK_AIR || a == Action.LEFT_CLICK_BLOCK || a == Action.RIGHT_CLICK_AIR || a == Action.RIGHT_CLICK_BLOCK)) {
                        if (hasCD && CheggItem.forfeit.isSimilar(hand)) {
                            plr.setForfeited();
                            game.endTurn(plr);
                        } else if (hasCD && CheggItem.endTurn.isSimilar(hand)) {
                            game.endTurn(plr);
                        } else if (realCheggPlayer.lastWasMinion) {
                            if (event.getClickedBlock() != null) {
                                CheggMinionClicked(realCheggPlayer, event.getClickedBlock().getLocation());
                            }
                        } else if (a == Action.RIGHT_CLICK_BLOCK) {
                            Block block = event.getClickedBlock();
                            if (block == null) return;

                            Location location = block.getLocation();
                            CheggMinion minion = CheggMinion.toMinion(hand);

                            if (game.isTurn(plr)) {
                                if (minion != null) {
                                    if (game.isInPlayerBounding(plr, location)) {
                                        PlacingResult res = game.attemptPlaceMinion(plr, minion, location);
                                        if (res == PlacingResult.Successful) {
                                            plr.getPlayer().sendMessage("Place!");
                                            if (game.getGameState() == GameState.PlacingVillagers) {
                                                game.endTurn(plr);
                                            }
                                        } else {
                                            plr.getPlayer().sendMessage("Minion already exists!");
                                        }
                                    } else {
                                        plr.getPlayer().sendMessage("Not within bounds!");
                                    }
                                } else {
                                    plr.getPlayer().sendMessage("Not valid minion!");
                                }
                            } else {
                                plr.getPlayer().sendMessage("Not your turn!");
                            }
                        }
                    }
                }
            }
        }
    }

    public static void CheggPlayerMove(PlayerMoveEvent event) {
        Player realPlr = event.getPlayer();

        CheggPlayer plr = Chegg.getCheggPlayer(realPlr);

        if (plr != null) {
            Cancellable c = (Cancellable) event;
            if (plr.inGame()) {

                CheggGame game = plr.getGame();
                Location loc = null;
                boolean movementScan = false;

                if (game == null) return;

                if (!game.isWithinFloorArea(event.getTo())) {
                    c.setCancelled(true);
                }

                if (!game.isTurn(plr)) return;

                if (plr instanceof RealCheggPlayer realCheggPlayer) {
                    Player p = plr.getPlayer();

                    if (realCheggPlayer.getSelectedMinion() != null) return;

                    double DISTANCE_TO_RAYTRACE = 5.0;
                    RayTraceResult result = p.getWorld().rayTraceBlocks(p.getEyeLocation(), p.getLocation().getDirection(), DISTANCE_TO_RAYTRACE);
                    if (result != null) {
                        Location location = result.getHitPosition().toLocation(p.getWorld());
                        Block target = location.getBlock();
                        loc = target.getLocation().clone().subtract(0, 1, 0);
                    }

                    if (loc != null) {
                        if (game.isWithinFloorArea(loc)) {
                            movementScan = true;
                        }
                    }

                    if (loc != realCheggPlayer.getLastLooked()) {

                        if (realCheggPlayer.getLastChanged() != null) {
                            for (Block b : realCheggPlayer.getLastChanged()) {
                                game.setBlockBackToOriginal(b);
                            }
                        }
                    }

                    realCheggPlayer.setLastWasMinion(false);
                    realCheggPlayer.setLastChanged(null);

                    if (movementScan) {
                        List<Block> changes = new ArrayList<>();

                        CheggPlacedMinion minion = game.getMinionAtLocation(loc);

                        if (minion == null) return;
                        if (minion.getOwner() != plr) return;

                        Block block = loc.getBlock();

                        block.setType(Chegg.HOVER_MINION);
                        changes.add(block);

                        realCheggPlayer.setLastChanged(changes);
                        realCheggPlayer.setLastWasMinion(true);
                    }

                    realCheggPlayer.setLastLooked(loc);
                }
            }
        }
    }

    public static void CheggPlayerInteractInventory(InventoryInteractEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer((Player) event.getWhoClicked());

        if (plr != null) {
            Cancellable c = (Cancellable) event;
            if (plr.inGame()) c.setCancelled(true);
        }
    }

    public static void CheggPlayerClickInventory(InventoryClickEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer((Player) event.getWhoClicked());

        if (plr != null) {
            Cancellable c = (Cancellable) event;
            if (plr.inGame()) c.setCancelled(true);

            Inventory inv = event.getInventory();
            if (inv.getHolder(false) instanceof CheggGui cheggGui) {
                cheggGui.onClick(event, plr.getPlayer());
            }
        }
    }

    public static void CheggPlayerOpenInventory(InventoryOpenEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer((Player) event.getPlayer());

        if (plr != null) {
            if (plr.inGame()) {
                Inventory inv = event.getInventory();
                if (inv.getHolder(false) instanceof CheggGui cheggGui) {
                    cheggGui.onOpen(event, plr.getPlayer());
                }
            }
        }
    }

    public static void CheggPlayerCloseInventory(InventoryCloseEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer((Player) event.getPlayer());

        if (plr != null) {
            if (plr.inGame()) {
                Inventory inv = event.getInventory();
                if (inv.getHolder(false) instanceof CheggGui cheggGui) {
                    cheggGui.onClose(event, plr.getPlayer());
                }
            }
        }
    }

    public static void CheggPlayerChangedMainHand(PlayerItemHeldEvent event) {
        CheggPlayer plr = Chegg.getCheggPlayer(event.getPlayer());

        if (plr != null) {
            if (plr.inGame()) {
                if (plr instanceof RealCheggPlayer realCheggPlayer) {
                    CheggMinionSelectHand(realCheggPlayer, event.getNewSlot());
                }
            }
        }
    }
}
