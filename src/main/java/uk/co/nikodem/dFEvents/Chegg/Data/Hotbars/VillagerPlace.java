package uk.co.nikodem.dFEvents.Chegg.Data.Hotbars;

import uk.co.nikodem.dFEvents.Chegg.Data.CheggMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.RealCheggPlayer;

public class VillagerPlace implements CheggHotbar {
    @Override
    public void applyToPlayer(RealCheggPlayer plr) {
        setBase(plr, CheggHotbar.NotYourTurn);
        setHotbarItem1(plr, CheggMinion.Villager);
        setSelected(plr, 0);
    }

    @Override
    public String getName() {
        return "Villager Place";
    }
}
