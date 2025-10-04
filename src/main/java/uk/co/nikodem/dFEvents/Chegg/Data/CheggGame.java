package uk.co.nikodem.dFEvents.Chegg.Data;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Rotation;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemFrame;
import uk.co.nikodem.dFEvents.Chegg.Chegg;
import uk.co.nikodem.dFEvents.Chegg.Data.Hotbars.CheggHotbar;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.CheggPlayer;
import uk.co.nikodem.dFEvents.Chegg.GUI.CheggChoosingDeck;

import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.*;
import uk.co.nikodem.dFEvents.DFEvents;

import javax.annotation.Nullable;
import java.util.*;

public class CheggGame {
    private final CheggPlayer plr1;
    private final CheggPlayer plr2;
    private final HashMap<Location, Material> replacedBlocks = new HashMap<>();
    private final List<CheggPlacedMinion> placedMinions = new ArrayList<>();

    private CheggBoard board;

    private Location boardStart;
    private Location boardEnd;

    private Location floorStart;
    private Location floorEnd;

    private Location p1start;
    private Location p2start;
    private Location p1end;
    private Location p2end;

    private Boolean turnIsFirst = true;

    private GameState state = GameState.Unknown;

    public CheggGame(CheggPlayer Aplr1, CheggPlayer Aplr2) {
        this.plr1 = Aplr1;
        this.plr2 = Aplr2;
    }

    public void addBlockToReplaced(Location location, Material type) {
        replacedBlocks.put(location, type);
    }

    public void addBlockToReplaced(Location location) {
        addBlockToReplaced(location, location.getWorld().getBlockAt(location).getType());
    }

    public CheggPlayer getPlr1() {
        return this.plr1;
    }

    public CheggPlayer getPlr2() {
        return this.plr2;
    }

    public GameState getGameState() {
        return this.state;
    }

    public Location getBoardStart() {
        return this.boardStart;
    }

    public Location getBoardEnd() {
        return this.boardEnd;
    }

    public Location getPlayer1Start() {
        return this.p1start;
    }

    public Location getPlayer1End() {
        return this.p1end;
    }

    public Location getPlayer2Start() {
        return this.p2start;
    }

    public Location getPlayer2End() {
        return this.p2end;
    }

    public CheggBoard getBoard() {
        return this.board;
    }

    public boolean getTurnIsFirst() {
        return this.turnIsFirst;
    }

    public boolean isTurn(CheggPlayer plr) {
        if (plr == plr1 && turnIsFirst) {
            return true;
        } else return plr == plr2 && !turnIsFirst;
    }

    public boolean isInPlayerBounding(CheggPlayer plr, Location loc) {
        CheggBoard.TileSet set;
        if (plr == plr1) set = CheggBoard.TileSet.Player1;
        else if (plr == plr2) set = CheggBoard.TileSet.Player2;
        else return false;
        Material darkType = board.getTileType(set, CheggBoard.TileType.Dark);
        Material lightType = board.getTileType(set, CheggBoard.TileType.Light);

        Block block = loc.getBlock();
        Material blockType = block.getType();

        if (blockType == darkType || blockType == lightType) {
            return inBounds(this.boardStart, this.boardEnd, loc);
        }
        return false;
    }

    public boolean isWithinFloorArea(Location loc) {
        return inBounds(this.floorStart, this.floorEnd, loc, true);
    }

    public boolean inBounds(Location start, Location end, Location point, boolean ignoreHeight) {
        if (start == null || end == null) return false;
        if (start == point || end == point) return true;

        boolean isOnSameY = start.getBlockY() == end.getBlockY() && end.getBlockY() == point.getBlockY();
        if (!isOnSameY && !ignoreHeight) return false;

        boolean isWithinX = false;
        boolean isWithinZ = false;
        if (start.getBlockX() <= point.getBlockX() && point.getBlockX() <= end.getBlockX()) isWithinX = true;
        if (!isWithinX) return isWithinX;
        if (start.getBlockZ() <= point.getBlockZ() && point.getBlockZ() <= end.getBlockZ()) isWithinZ = true;
        if (!isWithinZ) return isWithinZ;

        return true;
    }

    public boolean inBounds(Location start, Location end, Location point) {
        return inBounds(start, end, point, false);
    }

    @Nullable
    public CheggPlacedMinion getMinionAtLocation(Block block) {
        if (block == null) return null;

        Location location = block.getLocation();

        for (CheggPlacedMinion q : placedMinions) {
            if (q.getLocation().equals(location)) {
                return q;
            }
        }

        return null;
    }

    @Nullable
    public CheggPlacedMinion getMinionAtLocation(Location location) {
        return getMinionAtLocation(location.getBlock());
    }

    public ItemFrame createNewItemFrame(Location location, CheggMinion minion) {


        HashMap<Block, Material> surroundingBlocks = new HashMap<>();

        // TODO: this workaround doesn't work very well

        if (Chegg.removeAdjacentBlocksForItemFrames) {
            // VERY hacky workaround to when the frames spawn
            // so that on bedrock they don't get stuck
            // and that it looks smoother on java
            surroundingBlocks.put(location.clone().add(1, 1, 0).getBlock(), location.clone().add(1, 1, 0).getBlock().getType());
            surroundingBlocks.put(location.clone().add(0, 1, 1).getBlock(), location.clone().add(0, 1, 1).getBlock().getType());
            surroundingBlocks.put(location.clone().subtract(1, 1, 0).getBlock(), location.clone().subtract(1, 1, 0).getBlock().getType());
            surroundingBlocks.put(location.clone().add(0, 1, 1).getBlock(), location.clone().add(0, 1, 1).getBlock().getType());
            surroundingBlocks.put(location.clone().add(0, 2, 0).getBlock(), location.clone().add(0, 2, 0).getBlock().getType());

            for (Map.Entry<Block, Material> b : surroundingBlocks.entrySet()) {
                b.getKey().setType(Material.AIR);
            }
        }

        Entity e = location.getWorld().spawnEntity(location.clone().add(0, 1, 0), turnIsFirst ? EntityType.GLOW_ITEM_FRAME : EntityType.ITEM_FRAME);
        ItemFrame frame = (ItemFrame) e;
        frame.setItem(minion.toItem(true));
        frame.setInvulnerable(true);
        frame.setGravity(false);
        frame.setFacingDirection(BlockFace.UP);
        frame.setRotation(turnIsFirst ? Rotation.CLOCKWISE : Rotation.COUNTER_CLOCKWISE);
        // plr 1 -> 2 turns
        // plr 2 -> 6 turns

        if (Chegg.removeAdjacentBlocksForItemFrames) {
            Bukkit.getScheduler().runTaskLater(DFEvents.plugin, () -> {
                for (Map.Entry<Block, Material> b : surroundingBlocks.entrySet()) {
                    b.getKey().setType(b.getValue());
                }
            }, 1L);
        }

        return frame;
    }

    public PlacingResult attemptPlaceMinion(CheggPlayer plr, CheggMinion minion, Block block) {

        if (plr == null) return PlacingResult.InvalidPlayer;
        if (minion == null) return PlacingResult.InvalidMinion;
        if (block == null) return PlacingResult.InvalidLocation;

        Location location = block.getLocation();

        if (!inBounds(getBoardStart(), getBoardEnd(), location)) return PlacingResult.OutOfBounds;

        var atLoc = getMinionAtLocation(location);
        if (atLoc != null) {
            return PlacingResult.AlreadyTaken;
        }

        ItemFrame frame = createNewItemFrame(location, minion);

        CheggPlacedMinion placedMinion = new CheggPlacedMinion(minion, plr, frame);
        placedMinion.setLocation(location);

        placedMinions.add(placedMinion);

        minion.onPlace(plr);

        return PlacingResult.Successful;
    }

    public PlacingResult attemptPlaceMinion(CheggPlayer plr, CheggMinion minion, Location location) {
        return attemptPlaceMinion(plr, minion, location.getBlock());
    }

    public PlacingResult attemptMoveMinion(CheggPlacedMinion minion, Block block) {

        if (minion == null) return PlacingResult.InvalidMinion;
        if (!placedMinions.contains(minion)) return PlacingResult.NotAlreadyPlaced;

        if (block == null) return PlacingResult.InvalidLocation;
        Location location = block.getLocation();

        if (!inBounds(getBoardStart(), getBoardEnd(), location)) return PlacingResult.OutOfBounds;

        var atLoc = getMinionAtLocation(location);
        if (atLoc != null) {
            return PlacingResult.AlreadyTaken;
        }

        ItemFrame frame = minion.getItemFrame();
        if (frame == null) return PlacingResult.InvalidMinion;

        minion.setLocation(location);

        if (Chegg.resummonItemFrames) {
            frame.remove();

            frame = createNewItemFrame(location, minion.getMinion());
            minion.reassignItemFrame(frame);
        } else {
            frame.teleport(location.clone().add(0, 1, 0));
        }

        minion.getMinion().onMove(minion.getOwner());

        return PlacingResult.Successful;
    }

    public PlacingResult attemptMoveMinion(CheggPlacedMinion minion, Location location) {
        return attemptMoveMinion(minion, location.getBlock());
    }

    public void setGameState(GameState newState) {
        if (newState != null) {
            this.state = newState;
        }
    }

    public void swapPlayers(CheggPlayer plrCurrent) {
        if (plrCurrent == plr1 && turnIsFirst) {
            // plr 1 swapping to plr 2
            turnIsFirst = false; // now plr 2
            this.plr2.turnStarted();
        } else if (plrCurrent == plr2 && !turnIsFirst) {
            turnIsFirst = true; // now plr 1
            this.plr1.turnStarted();
        }
    }

    public void endTurn(CheggPlayer plrCurrent) {
        if (plrCurrent.getForfeited()) {
            endGame();
        } else {
            if (!turnIsFirst) nextRound();
            plrCurrent.setHotbar(CheggHotbar.NotYourTurn);
            plrCurrent.sendMessage("Your turn has ended!");
            swapPlayers(plrCurrent);
        }
    }

    public void nextRound() {
        plr1.incrementMana();
        plr2.incrementMana();

        if (getGameState() == GameState.PlacingVillagers) {
            setGameState(GameState.MainLoop);
        }
    }

    public void setBoardBounds(Location start, Location end) {
        this.boardStart = start;
        this.boardEnd = end;
    }

    public void setFloorBounds(Location start, Location end) {
        this.floorStart = start;
        this.floorEnd = end;
    }

    public boolean p1Check(Material type) {
        return getBoard().getTileType(CheggBoard.TileSet.Player1, CheggBoard.TileType.Dark) == type
        || getBoard().getTileType(CheggBoard.TileSet.Player1, CheggBoard.TileType.Light) == type;
    }

    public boolean p2Check(Material type) {
        return getBoard().getTileType(CheggBoard.TileSet.Player2, CheggBoard.TileType.Dark) == type
                || getBoard().getTileType(CheggBoard.TileSet.Player2, CheggBoard.TileType.Light) == type;
    }

    public void findPlayerBounds() {
        if (this.boardStart == null) {
            return;
        }

        Location firstP1 = null;
        Location finP1 = null;

        Location firstP2 = null;
        Location finP2 = null;

        for (int ii = 0; ii < Chegg.BOARD_HEIGHT; ii++) {
            for (int i = 0; i < Chegg.BOARD_WIDTH; i++) {
                Location point = getBoardStart().clone().add(i, 0, ii);
                Block block = point.getBlock();
                Material type = block.getType();

                if (p1Check(type)) {
                    if (firstP1 == null) {
                        firstP1 = point;
                    }
                    finP1 = point;
                } else if (p2Check(type)) {
                    if (firstP2 == null) {
                        firstP2 = point;
                    }
                    finP2 = point;
                }
            }
        }

        this.p1start = firstP1;
        this.p1end = finP1;
        this.p2start = firstP2;
        this.p2end = finP2;
    }

    public void createBoard(CheggBoard board, Location loc) {
        this.board = board;
        board.build(this, loc);
        findPlayerBounds();
    }

    public List<CheggMinion> shuffleDeck(List<CheggMinion> deck) {
        List<CheggMinion> newDeck = new ArrayList<>();

        while (!deck.isEmpty()) {
            int index = (int)(Math.random() * deck.size());
            CheggMinion minion = deck.get(index);
            deck.remove(index);
            newDeck.add(minion);
        }

        return newDeck;
    }

    public void getDeckUpdate(CheggPlayer plr) {
        if (getGameState() == GameState.CreatingDeck) {
            if ((getPlr1().getHasChosenDeck() && getPlr1().getDeck().size() == Chegg.DECK_SIZE)
                    && (getPlr2().getHasChosenDeck() && getPlr2().getDeck().size() == Chegg.DECK_SIZE)) {

                getPlr1().sendMessage("Your decks have been shuffled!");
                getPlr2().sendMessage("Your decks have been shuffled!");

                getPlr1().setDeck(shuffleDeck(getPlr1().getDeck()));
                getPlr2().setDeck(shuffleDeck(getPlr2().getDeck()));

                setGameState(GameState.PlacingVillagers);
                getPlr1().turnStarted();
                getPlr2().setHotbar(CheggHotbar.NotYourTurn);
            }
        }
    }

    @Nullable
    public Integer getIndexOfBlock(Block block) {
        Location loc = block.getLocation();
        Integer index = null;
        if (isWithinFloorArea(loc)) {
            int x = loc.getBlockX() - getBoardStart().getBlockX();
            int y = loc.getBlockZ() - getBoardStart().getBlockZ();

            x = Math.max(x, 0);

            index = x + (y*Chegg.BOARD_WIDTH);
        }

        return index;
    }

    public void setBlockBackToOriginal(Block block) {
        Integer index = getIndexOfBlock(block);

        if (index != null) {
            Material original = getBoard().getBlocks().get(index);

            if (original != null) {
                block.setType(original);
            }
        }
    }

    @Nullable
    public CheggBoard.TileType getBlockType(Block block) {
        Integer index = getIndexOfBlock(block);
        CheggBoard.TileType type = null;

        if (index != null) {
            Material original = getBoard().getBlocks().get(index);

            if (getBoard().getTileType(CheggBoard.TileSet.Global, CheggBoard.TileType.Dark) == original) return CheggBoard.TileType.Dark;
            if (getBoard().getTileType(CheggBoard.TileSet.Player1, CheggBoard.TileType.Dark) == original) return CheggBoard.TileType.Dark;
            if (getBoard().getTileType(CheggBoard.TileSet.Player2, CheggBoard.TileType.Dark) == original) return CheggBoard.TileType.Dark;

            if (getBoard().getTileType(CheggBoard.TileSet.Global, CheggBoard.TileType.Light) == original) return CheggBoard.TileType.Light;
            if (getBoard().getTileType(CheggBoard.TileSet.Player1, CheggBoard.TileType.Light) == original) return CheggBoard.TileType.Light;
            if (getBoard().getTileType(CheggBoard.TileSet.Player2, CheggBoard.TileType.Light) == original) return CheggBoard.TileType.Light;

            Material[] darks = getBoard().getOtherTileTypes(CheggBoard.TileType.Dark);
            if (darks != null) {
                for (Material d : darks) {
                    if (original == d) return CheggBoard.TileType.Dark;
                }
            }

            Material[] lights = getBoard().getOtherTileTypes(CheggBoard.TileType.Light);
            if (lights != null) {
                for (Material l : lights) {
                    if (original == l) return CheggBoard.TileType.Light;
                }
            }
        }

        return type;
    }

    public void startGame() {

        setGameState(GameState.CreatingDeck);

        getPlr1().addToGame(this);
        getPlr2().addToGame(this);

        getPlr1().openGui(new CheggChoosingDeck());
        getPlr2().openGui(new CheggChoosingDeck());

        getPlr1().teleport(getBoardStart());
        getPlr2().teleport(getBoardEnd());

        Chegg.registerGame(this);
    }

    public void endGame(boolean serverClosing) {
        for (Map.Entry<Location, Material> entry : replacedBlocks.entrySet()) {
            entry.getKey().getWorld().getBlockAt(entry.getKey()).setType(entry.getValue());
        }

        for (CheggPlacedMinion minion : placedMinions) {
            ItemFrame f = minion.getItemFrame();
            f.setItem(null);
            f.remove();
        }

        getPlr1().removeFromGame(this);
        getPlr2().removeFromGame(this);

        if (!serverClosing) {
            Chegg.unregisterGame(this);
        }
    }

    public void endGame() {
        endGame(false);
    }

    public static void ServerClosing() {
        Iterator<CheggGame> it = Chegg.getActiveGames().iterator();
        while (it.hasNext()) {
            CheggGame game = it.next();
            if (game != null) {
                game.endGame(true);
                it.remove();
            }
        }
    }
}
