package uk.co.nikodem.dFEvents.Chegg.Data.Hotbars;

import uk.co.nikodem.dFEvents.Chegg.Data.CheggItem;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.RealCheggPlayer;

public class NotYourTurn implements CheggHotbar {
    @Override
    public void applyToPlayer(RealCheggPlayer plr) {
        clearInventory(plr);
        setSelected(plr, 0);
        setHotbarItem9(plr, CheggItem.forfeit);
    }

    @Override
    public String getName() {
        return "Not Your Turn";
    }
}
