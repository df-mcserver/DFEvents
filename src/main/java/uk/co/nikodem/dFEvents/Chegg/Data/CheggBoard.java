package uk.co.nikodem.dFEvents.Chegg.Data;

import org.bukkit.Location;
import org.bukkit.Material;
import uk.co.nikodem.dFEvents.Chegg.Builders.CheggBoardBuilder;
import uk.co.nikodem.dFEvents.Chegg.Chegg;

import static uk.co.nikodem.dFEvents.Chegg.Builders.CheggBoardBuilder.LTI;

import javax.annotation.Nullable;
import java.util.List;

public class CheggBoard {

    public static CheggBoard Basic = new CheggBoardBuilder("Basic", Material.GRASS_BLOCK)
            .setToDefaults()
            .create();

    public static CheggBoard Bridge = new CheggBoardBuilder("Bridge", Material.SPRUCE_PLANKS)
            .setToDefaults()
            .addAbleDarkTiles(Material.DARK_OAK_PLANKS)
            .addAbleLightTiles(Material.SPRUCE_PLANKS)
            .fillArea(4, 0, 6, 8, Material.WATER)
            .setBlock(LTI(4, 3), Material.SPRUCE_PLANKS)
            .setBlock(LTI(4, 4), Material.DARK_OAK_PLANKS)
            .setBlock(LTI(5, 3), Material.DARK_OAK_PLANKS)
            .setBlock(LTI(5, 4), Material.SPRUCE_PLANKS)
            .create();

    public static CheggBoard Nether = new CheggBoardBuilder("Nether", Material.NETHERRACK)
            .setDarkTiles(Material.NETHER_BRICKS, Material.RED_TERRACOTTA, Material.BLUE_TERRACOTTA)
            .setLightTiles(Material.NETHERRACK, Material.TERRACOTTA, Material.LIGHT_BLUE_TERRACOTTA)
            .setFloorTiles(Material.NETHER_WART_BLOCK, Material.WARPED_WART_BLOCK)
            .addAbleDarkTiles(Material.SOUL_SAND)
            .fill()
            .fillArea(4, 0, 5, 3, Material.LAVA)
            .fillArea(3, 0, 4, 2, Material.MAGMA_BLOCK)
            .fillArea(5, 0, 6, 2, Material.MAGMA_BLOCK)
            .fillArea(5, 5, 6, 8, Material.LAVA)
            .fillArea(4, 6, 5, 8, Material.MAGMA_BLOCK)
            .fillArea(6, 6, 7, 8, Material.MAGMA_BLOCK)
            .setBlock(LTI(3, 2), Material.SOUL_SAND)
            .setBlock(LTI(4, 3), Material.SOUL_SAND)
            .setBlock(LTI(5, 2), Material.SOUL_SAND)
            .setBlock(LTI(5, 4), Material.SOUL_SAND)
            .setBlock(LTI(4, 5), Material.SOUL_SAND)
            .setBlock(LTI(6, 5), Material.SOUL_SAND)
            .fillPlr1()
            .fillPlr2()
            .create();

    public static CheggBoard End = new CheggBoardBuilder("End", Material.END_STONE)
            .setDarkTiles(Material.END_STONE_BRICKS, Material.RED_TERRACOTTA, Material.BLUE_TERRACOTTA)
            .setLightTiles(Material.END_STONE, Material.TERRACOTTA, Material.LIGHT_BLUE_TERRACOTTA)
            .setFloorTiles(Material.RED_CONCRETE, Material.BLUE_CONCRETE)
            .fill()
            .fillArea(3, 0, 7, 1, Material.SCULK)
            .fillArea(4, 1, 6, 3, Material.SCULK)

            .fillArea(3, 7, 7, 8, Material.SCULK)
            .fillArea(4, 5, 6, 7, Material.SCULK)
            .fillPlr1()
            .fillPlr2()
            .create();

    public static CheggBoard[] boards = {
            Basic,
            Bridge,
            Nether,
            End
    };

    private final String name;

    private final List<Material> blocks;

    private final Material[] globalTiles;
    private final Material[] plr1Tiles;
    private final Material[] plr2Tiles;
    private final Material[] otherDarkTiles;
    private final Material[] otherLightTiles;
    private final Material[] floorTiles;

    public static enum TileSet {
        Global,
        Player1,
        Player2,
        Floor
    }

    public static enum TileType {
        Dark, // or player 1
        Light // or player 2
    }

    public CheggBoard(
            String name,
            List<Material> blocks,
            Material darkTile,
            Material lightTile,
            Material player1DarkTile,
            Material player1LightTile,
            Material player2DarkTile,
            Material player2LightTile,
            List<Material> ableDarkTiles,
            List<Material> ableLightTiles,
            Material player1Floor,
            Material player2Floor
        ) {
        this.name = name;
        this.blocks = blocks;
        this.globalTiles = new Material[]{darkTile, lightTile};
        this.plr1Tiles = new Material[]{player1DarkTile, player1LightTile};
        this.plr2Tiles = new Material[]{player2DarkTile, player2LightTile};
        this.floorTiles = new Material[]{player1Floor, player2Floor};
        if (!ableDarkTiles.isEmpty()) {
            this.otherDarkTiles = ableDarkTiles.toArray(new Material[0]);
        } else {
            this.otherDarkTiles = null;
        }
        if (!ableLightTiles.isEmpty()) {
            this.otherLightTiles = ableLightTiles.toArray(new Material[0]);
        } else {
            this.otherLightTiles = null;
        }
    }

    public String getName() {
        return this.name;
    }

    public List<Material> getBlocks() {
        return blocks;
    }

    public Material[] getGlobalTiles() {
        return this.globalTiles;
    }

    public Material[] getPlr1Tiles() {
        return this.plr1Tiles;
    }

    public Material[] getPlr2Tiles() {
        return this.plr2Tiles;
    }

    public Material[] getFloorTiles() {
        return this.floorTiles;
    }

    @Nullable
    public Material getTileType(TileSet set, TileType type) {
        Material[] tileset = new Material[2];
        switch (set) {
            case Global -> tileset = globalTiles;
            case Player1 -> tileset = plr1Tiles;
            case Player2 -> tileset = plr2Tiles;
            case Floor -> tileset = floorTiles;
        }

        if (type == TileType.Dark) return tileset[0];
        else if (type == TileType.Light) return tileset[1];
        else return null;
    }

    @Nullable
    public Material[] getOtherTileTypes(TileType type) {
        if (type == TileType.Dark) return otherDarkTiles;
        else if (type == TileType.Light) return otherLightTiles;
        else return null;
    }

    public void build(CheggGame game, Location origin) {
        Location boardStart = origin.clone();
        Location floorStart = origin.clone().subtract(Chegg.BOARD_FLOOR_RADIUS, 1, Chegg.BOARD_FLOOR_RADIUS);
        Location current = floorStart.clone();

        int moved = 0;
        int i;

        Material floor1Mat = getTileType(TileSet.Floor, TileType.Dark);
        Material floor2Mat = getTileType(TileSet.Floor ,TileType.Light);

        if (floor1Mat != null && floor2Mat != null) {
            boolean floor1 = true;
            for (int ii = 0; ii < Chegg.BOARD_WIDTH+(Chegg.BOARD_FLOOR_RADIUS*2); ii++) {
                for (i = 0; i < Chegg.BOARD_HEIGHT+(Chegg.BOARD_FLOOR_RADIUS*2); i++) {
                    game.addBlockToReplaced(current.clone());
                    origin.getWorld().getBlockAt(current.clone()).setType(floor1 ? floor1Mat : floor2Mat);

                    if (ii < Chegg.BOARD_FLOOR_RADIUS
                            || i < Chegg.BOARD_FLOOR_RADIUS
                            || i >= Chegg.BOARD_HEIGHT+Chegg.BOARD_FLOOR_RADIUS
                    || ii >= Chegg.BOARD_FLOOR_RADIUS+Chegg.BOARD_WIDTH
                    ) {
                        for (int repeat = 1; repeat < 5; repeat++) {
                            game.addBlockToReplaced(current.clone().add(0, repeat, 0));
                            origin.getWorld().getBlockAt(current.clone().add(0, repeat, 0)).setType(Material.AIR);
                        }
                        game.addBlockToReplaced(current.clone().subtract(0, 1, 0));
                    }

                    current.add(0, 0, 1);
                }
                moved++;
                current = floorStart.clone().add(moved, 0, 0);
                if (moved >= (Chegg.BOARD_WIDTH+(Chegg.BOARD_FLOOR_RADIUS*2))/2) {
                    floor1 = false;
                }
            }
        }

        Location floorEnd = floorStart.clone().add(Chegg.BOARD_WIDTH+(Chegg.BOARD_FLOOR_RADIUS*2)-1, 0, Chegg.BOARD_HEIGHT+(Chegg.BOARD_FLOOR_RADIUS*2)-1);

        Location start = boardStart.clone();
        Location end;

        i = 0;
        moved = 0;
        current = start.clone();
        for (Material block : blocks) {
            for (int repeat = 1; repeat < 4; repeat++) {
                game.addBlockToReplaced(current.clone().add(0, repeat, 0));
                origin.getWorld().getBlockAt(current.clone().add(0, repeat, 0)).setType(Material.AIR);
            }
            if (block == Material.WATER || block == Material.LAVA) {
                origin.getWorld().getBlockAt(current.clone().add(0, 1, 0)).setType(Material.BARRIER);
                if (moved == 0) {
                    origin.getWorld().getBlockAt(current.clone().subtract(0, 0, 1)).setType(Material.BARRIER);
                } else if (moved == Chegg.BOARD_HEIGHT-1) {
                    origin.getWorld().getBlockAt(current.clone().add(0, 0, 1)).setType(Material.BARRIER);
                }
            }
            game.addBlockToReplaced(current.clone());
            origin.getWorld().getBlockAt(current).setType(block);

            i++;
            current.add(1, 0, 0);
            if (i >= Chegg.BOARD_WIDTH) {
                i = 0;
                moved++;
                current = boardStart.clone().add(0, 0, moved);
            }
        }

        end = boardStart.clone().add(Chegg.BOARD_WIDTH-1, 0, moved-1);

        game.setBoardBounds(start, end);
        game.setFloorBounds(floorStart, floorEnd);
    }
}
