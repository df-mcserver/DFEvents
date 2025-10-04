package uk.co.nikodem.dFEvents.Chegg.Data.Attacks;

import org.bukkit.Location;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggPlacedMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.AttackType;

import java.util.List;

public class Explosion implements CheggAttack {
    @Override
    public String getName() {
        return "Explosion";
    }

    @Override
    public AttackType getAttackType() {
        return AttackType.Independent;
    }

    @Override
    public List<Location> getAttackLocations(CheggPlacedMinion minion, CheggGame game, Location origin) {
        return List.of();
    }
}
