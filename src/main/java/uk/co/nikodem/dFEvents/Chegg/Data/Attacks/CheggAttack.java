package uk.co.nikodem.dFEvents.Chegg.Data.Attacks;

import org.bukkit.Location;
import org.bukkit.block.Block;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggPlacedMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.*;

import java.util.ArrayList;
import java.util.List;

public interface CheggAttack {
    CheggAttack Directions_4 = new Directions_4();
    CheggAttack Lateral_4 = new Lateral_4();
    CheggAttack Moved_To = new Moved_To();
    CheggAttack Explosion = new Explosion();
    CheggAttack None = new None();

    AttackType getAttackType(); // show the attack icon & be able to attack

    String getName();
    List<Location> getAttackLocations(CheggPlacedMinion minion, CheggGame game, Location origin);

    default List<Block> getAttackBlocks(CheggPlacedMinion minion, CheggGame game, Location origin) {
        List<Location> locs = getAttackLocations(minion, game, origin);
        List<Block> blocks = new ArrayList<>();

        for (Location loc : locs) {
            blocks.add(loc.getBlock());
        }

        return blocks;
    }

    default boolean locationFitsAttack(CheggPlacedMinion minion, CheggGame game, Location origin, Location point) {
        List<Location> locs = getAttackLocations(minion, game, origin);

        for (Location loc : locs) {
            if (point.equals(loc)) {
                return true;
            }
        }

        return false;
    }
}
