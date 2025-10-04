package uk.co.nikodem.dFEvents.Chegg.Data.Attacks;

import org.bukkit.Location;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggPlacedMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.AttackType;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Moved_To implements CheggAttack {
    @Override
    public String getName() {
        return "Moved To";
    }

    @Override
    public AttackType getAttackType() {
        return AttackType.Submissive;
    }

    @Override
    public List<Location> getAttackLocations(CheggPlacedMinion minion, CheggGame game, Location origin) {
        List<Location> locs = minion.getMinion().getMovement().getMovementLocations(game, origin);
        List<Location> res = new ArrayList<>();

        for (Location loc : locs) {
            CheggPlacedMinion placedMinion = game.getMinionAtLocation(loc);

            if (placedMinion == null) continue;
            if (minion.getOwner() == placedMinion.getOwner()) continue;

            res.add(loc);
        }

        return res;
    }
}
