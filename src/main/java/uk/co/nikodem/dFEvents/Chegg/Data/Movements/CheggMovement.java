package uk.co.nikodem.dFEvents.Chegg.Data.Movements;

import org.bukkit.Location;
import org.bukkit.block.Block;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.MovementType;

import java.util.ArrayList;
import java.util.List;

public interface CheggMovement {
    CheggMovement Surrounding_8 = new Surrounding_8();
    CheggMovement Lateral_4 = new Lateral_4();
    CheggMovement Front_3 = new Front_3();
    CheggMovement Away_2_Lateral_4 = new Away_2_Lateral_4();
    CheggMovement Directional_2_Star = new Directional_2_Star();

    MovementType getMovementType(); // show the move icon & be able to move

    String getName();
    List<Location> getMovementLocations(CheggGame game, Location origin);

    default List<Block> getMovementBlocks(CheggGame game, Location origin) {
        List<Location> locs = getMovementLocations(game, origin);
        List<Block> blocks = new ArrayList<>();

        for (Location loc : locs) {
            blocks.add(loc.getBlock());
        }

        return blocks;
    }

    default boolean locationFitsMovement(CheggGame game, Location origin, Location point) {
        List<Location> locs = getMovementLocations(game, origin);

        for (Location loc : locs) {
            if (point.equals(loc)) {
                return true;
            }
        }

        return false;
    }
}
