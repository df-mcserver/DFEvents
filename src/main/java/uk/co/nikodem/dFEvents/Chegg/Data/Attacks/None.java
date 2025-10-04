package uk.co.nikodem.dFEvents.Chegg.Data.Attacks;

import org.bukkit.Location;
import org.bukkit.block.Block;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggPlacedMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.AttackType;

import java.util.List;

public class None implements CheggAttack {
    @Override
    public String getName() {
        return "None";
    }

    @Override
    public AttackType getAttackType() {
        return AttackType.Inactive;
    }

    @Override
    public List<Location> getAttackLocations(CheggPlacedMinion minion, CheggGame game, Location origin) {
        return List.of();
    }

    @Override
    public List<Block> getAttackBlocks(CheggPlacedMinion minion, CheggGame game, Location origin) {
        return List.of();
    }
}
