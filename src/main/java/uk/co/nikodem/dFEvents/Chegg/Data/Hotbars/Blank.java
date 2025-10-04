package uk.co.nikodem.dFEvents.Chegg.Data.Hotbars;

import uk.co.nikodem.dFEvents.Chegg.Data.Players.RealCheggPlayer;

public class Blank implements CheggHotbar {
    @Override
    public void applyToPlayer(RealCheggPlayer plr) {
        clearInventory(plr);
    }

    @Override
    public String getName() {
        return "Blank";
    }
}
