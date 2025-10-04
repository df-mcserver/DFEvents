package uk.co.nikodem.dFEvents.Chegg.Builders;

import org.bukkit.Material;
import uk.co.nikodem.dFEvents.Chegg.Chegg;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggBoard;

import javax.annotation.Nullable;
import java.util.*;

public class CheggBoardBuilder {

    private Material darkTile;
    private Material lightTile;
    private Material player1DarkTile;
    private Material player1LightTile;
    private Material player2DarkTile;
    private Material player2LightTile;
    private Material player1floor;
    private Material player2floor;
    private final String name;
    private final Material icon;

    private List<Material> ableDarkTiles = new ArrayList<>(); // dark tiles minions can move on
    private List<Material> ableLightTiles = new ArrayList<>(); // light ^

    // the builder is pretty restrictive, and you can thank phantoms for it :)
    // as per chegg rules, boards need to be 10x8. this builder is built around that

    private List<Material> blocks = new ArrayList<>();

    /**
     * Create the builder
     */
    public CheggBoardBuilder(String name, Material icon) {
        this.name = name;
        this.icon = icon;
    }

    /**
     * Sets the board to the basic board.
     * the basic board is literally just this function lol
     * <p>Sets all dark tiles, light tiles, floor tiles and fills everything in.</p>
     */
    public CheggBoardBuilder setToDefaults() {
        darkTile = Material.BLACKSTONE;
        lightTile = Material.SNOW_BLOCK;
        player1DarkTile = Material.RED_TERRACOTTA;
        player1LightTile = Material.TERRACOTTA;
        player2DarkTile = Material.BLUE_TERRACOTTA;
        player2LightTile = Material.LIGHT_BLUE_TERRACOTTA;
        player1floor = Material.TERRACOTTA;
        player2floor = Material.LIGHT_BLUE_TERRACOTTA;

        fill();
        fillPlr1();
        fillPlr2();

        return this;
    }

    /**
     * Forks off of an already existing board
     * @param base The board to fork off of
     */
    public CheggBoardBuilder fork(CheggBoard base) {
        darkTile = base.getTileType(CheggBoard.TileSet.Global, CheggBoard.TileType.Dark);
        lightTile = base.getTileType(CheggBoard.TileSet.Global, CheggBoard.TileType.Light);
        player1DarkTile = base.getTileType(CheggBoard.TileSet.Player1, CheggBoard.TileType.Dark);
        player1LightTile = base.getTileType(CheggBoard.TileSet.Player1, CheggBoard.TileType.Light);
        player2DarkTile = base.getTileType(CheggBoard.TileSet.Player2, CheggBoard.TileType.Dark);
        player2LightTile = base.getTileType(CheggBoard.TileSet.Player2, CheggBoard.TileType.Light);
        blocks = base.getBlocks();

        if (base.getOtherTileTypes(CheggBoard.TileType.Dark) != null) {
            ableDarkTiles = Arrays.stream(Objects.requireNonNull(base.getOtherTileTypes(CheggBoard.TileType.Dark))).toList();
        }
        if (base.getOtherTileTypes(CheggBoard.TileType.Light) != null) {
            ableLightTiles = Arrays.stream(Objects.requireNonNull(base.getOtherTileTypes(CheggBoard.TileType.Light))).toList();
        }
        return this;
    }

    /**
     * Adds a block to the list of blocks.
     * <p>Be careful to not exceed the 80 block limit!</p>
     * @param block The material to add
     */
    public CheggBoardBuilder addBlock(Material block) {
        blocks.add(block);
        return this;
    }

    /**
     * Sets an already existing block to a new one
     * @param i The index of the block
     * @param block The material to replace with
     */
    public CheggBoardBuilder setBlock(int i, Material block) {
        if ((long) blocks.size() <= i) {
            addBlock(block);
        } else {
            blocks.set(i, block);
        }
        return this;
    }

    /**
     * Add dark tiles that the minions are allowed to move to
     * @param blocks The material(s) to add
     */
    public CheggBoardBuilder addAbleDarkTiles(Material... blocks) {
        ableDarkTiles.addAll(Arrays.asList(blocks));
        return this;
    }

    /**
     * Add light tiles that the minions are allowed to move to
     * @param blocks The material(s) to add
     */
    public CheggBoardBuilder addAbleLightTiles(Material... blocks) {
        ableLightTiles.addAll(Arrays.asList(blocks));
        return this;
    }

    /**
     * Fills the board with 80 blocks in a checker formation, using the dark & light tiles selected.
     * <p>Very important, unless you're manually setting 80 blocks!</p>
     */
    public CheggBoardBuilder fill() { // checker formation
        if (darkTile == null || lightTile == null) return null;
        int ii = 0;
        Material[] blocks = {null, null};
        blocks[0] = lightTile;
        blocks[1] = darkTile;
        for (int iy = 0; iy < Chegg.BOARD_HEIGHT; iy++) {
            for (int i = 0; i < Chegg.BOARD_WIDTH; i++) {
                setBlock(i+(iy*Chegg.BOARD_WIDTH), blocks[ii]);
                ii++;
                if (ii >= Arrays.stream(blocks).count()) ii = 0;
            }
            ii++;
            if (ii >= Arrays.stream(blocks).count()) ii = 0;
        }
        return this;
    }

    /**
     * Creates a checker formation, used for fillPlr1 and fillPlr2.
     * @param pos The list of positions
     * @param blocks the blocks to use
     * @param offset whether to start at 0 or 1
     */
    public void addToBlocksFromPos(List<Integer> pos, Material[] blocks, boolean offset) {
        int ii = offset ? 1 : 0;
        for (int b : pos) {
            setBlock(b, blocks[ii]);
            ii++;
            if (ii >= Arrays.stream(blocks).count()) ii = 0;
        }
    }

    /**
     * Creates a checker formation, used for fillPlr1 and fillPlr2.
     * @param pos The list of positions
     * @param blocks the blocks to use
     */
    public void addToBlocksFromPos(List<Integer> pos, Material[] blocks) {
        addToBlocksFromPos(pos, blocks, false);
    }

    /**
     * Fills the side for player 1
     * <p>Very important, unless you're manually setting it!</p>
     */
    public CheggBoardBuilder fillPlr1() {
        List<Integer> pos1 = new ArrayList<>();
        List<Integer> pos2 = new ArrayList<>();
        for (int i = 0; i < Chegg.BOARD_HEIGHT; i++) {
            pos1.add(1+(i*Chegg.BOARD_WIDTH)-1);
        }
        for (int i = 0; i < Chegg.BOARD_HEIGHT; i++) {
            pos2.add(2+(i*Chegg.BOARD_WIDTH)-1);
        }
        Material[] blocks = {null, null};
        blocks[0] = player1LightTile;
        blocks[1] = player1DarkTile;
        addToBlocksFromPos(pos1, blocks);
        addToBlocksFromPos(pos2, blocks, true);

        return this;
    }

    /**
     * Fills the side for player 2
     * <p>Very important, unless you're manually setting it!</p>
     */
    public CheggBoardBuilder fillPlr2() {
        List<Integer> pos1 = new ArrayList<>();
        List<Integer> pos2 = new ArrayList<>();
        for (int i = 0; i < Chegg.BOARD_HEIGHT; i++) {
            pos1.add(Chegg.BOARD_WIDTH-1+(i*Chegg.BOARD_WIDTH)-1);
        }
        for (int i = 0; i < Chegg.BOARD_HEIGHT; i++) {
            pos2.add(Chegg.BOARD_WIDTH+(i*Chegg.BOARD_WIDTH)-1);
        }
        Material[] blocks = {null, null};
        blocks[0] = player2LightTile;
        blocks[1] = player2DarkTile;
        addToBlocksFromPos(pos1, blocks);
        addToBlocksFromPos(pos2, blocks, true);

        return this;
    }

    /**
     * Fill an area with a block
     * @param x1 x co-ordinate 1
     * @param y1 y co-ordinate 1
     * @param x2 x co-ordinate 2
     * @param y2 y co-ordinate 2
     */
    public CheggBoardBuilder fillArea(int x1, int y1, int x2, int y2, Material block) {
        // x1 = 1, y1 = 3, x2 = 3, y2 = 5
        // WWWWWWWWWW 10
        // WWWWWWWWWW 20
        // WWWWWWWWWW 30
        // WXXXWWWWWW
        // WXXXWWWWWW
        // WXXXWWWWWW
        // WWWWWWWWWW
        // WWWWWWWWWW

        int origin = LTI(x1, y1); // 31
        int moveXMax = origin + (x2-x1); // 33

        int rowDown = 0;
        for (int ii = 0; ii < y2-y1; ii++) {
            int index = origin+(rowDown*Chegg.BOARD_WIDTH);
            for (int i = 0; i < x2-x1; i++) {
                setBlock(index, block);
                index++;
            }
            rowDown++;
        }

        return this;
    }

    /**
     * Sets all of the dark tiles used for the fill functions.
     * @param darkTile default dark tile
     * @param player1DarkTile dark tile for player 1
     * @param player2DarkTile dark tile for player 2
     */
    public CheggBoardBuilder setDarkTiles(Material darkTile, Material player1DarkTile, Material player2DarkTile) {
        this.darkTile = darkTile;
        this.player1DarkTile = player1DarkTile;
        this.player2DarkTile = player2DarkTile;
        return this;
    }

    /**
     * Sets all of the light tiles used for the fill functions.
     * @param lightTile default light tile
     * @param player1LightTile light tile for player 1
     * @param player2LightTile light tile for player 2
     */
    public CheggBoardBuilder setLightTiles(Material lightTile, Material player1LightTile, Material player2LightTile) {
        this.lightTile = lightTile;
        this.player1LightTile = player1LightTile;
        this.player2LightTile = player2LightTile;
        return this;
    }

    /**
     * Sets the floor tiles for the board
     * @param player1 tile for player 1
     * @param player2 tile for player 2
     */
    public CheggBoardBuilder setFloorTiles(Material player1, Material player2) {
        this.player1floor = player1;
        this.player2floor = player2;
        return this;
    }

    /**
     * Converts x and y to an index
     * @param x x co-ordinate
     * @param y y co-ordinate
     */
    public static int LTI(int x, int y) { // Location To Index (LTI for short typing reasons idk)
        //x: 0, y: 0 == 0
        //x: 1, y: 0 == 1
        //x: 1, y: 1 == 11
        //x: 0, y: 2 == 20
        //x: 10, y: 8 == 80

        return (y*Chegg.BOARD_WIDTH)+x;
    }

    /**
     * Turns into a useable board
     */
    @Nullable
    public CheggBoard create() {
        return new CheggBoard(
                name,
                blocks,
                darkTile,
                lightTile,
                player1DarkTile,
                player1LightTile,
                player2DarkTile,
                player2LightTile,
                ableDarkTiles,
                ableLightTiles,
                player1floor,
                player2floor
            );
    }
}
