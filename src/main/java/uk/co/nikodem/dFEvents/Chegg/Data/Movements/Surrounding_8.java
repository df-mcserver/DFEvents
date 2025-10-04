package uk.co.nikodem.dFEvents.Chegg.Data.Movements;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggBoard;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.MovementType;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Surrounding_8 implements CheggMovement {
    @Override
    public String getName() {
        return "Surrounding 8";
    }

    @Override
    public MovementType getMovementType() {
        return MovementType.Independent;
    }

    @Override
    public List<Location> getMovementLocations(CheggGame game, Location origin) {
        List<Location> locs = new ArrayList<>();

        locs.add(origin.clone().add(1, 0, 0));
        locs.add(origin.clone().add(1, 0, 1));
        locs.add(origin.clone().add(0, 0, 1));
        locs.add(origin.clone().subtract(1, 0, 0));
        locs.add(origin.clone().subtract(1, 0, 1));
        locs.add(origin.clone().subtract(0, 0, 1));
        locs.add(origin.clone().subtract(1, 0, 0).add(0, 0, 1));
        locs.add(origin.clone().subtract(0, 0, 1).add(1, 0, 0));

        Iterator<Location> it = locs.iterator();
        while (it.hasNext()) {
            Location loc = it.next();
            Block block = loc.getBlock();

            CheggBoard.TileType tile = game.getBlockType(block);
            boolean valid = false;

            if (tile == CheggBoard.TileType.Dark || tile == CheggBoard.TileType.Light) {
                // is valid
                valid = true;
            }

            if (!game.inBounds(game.getBoardStart(), game.getBoardEnd(), loc)
            || !valid) {
                it.remove();
            }
        }

        return locs;
    }
}
