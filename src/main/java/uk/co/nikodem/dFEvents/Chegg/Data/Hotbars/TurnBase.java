package uk.co.nikodem.dFEvents.Chegg.Data.Hotbars;

import uk.co.nikodem.dFEvents.Chegg.Data.CheggItem;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.RealCheggPlayer;

public class TurnBase implements CheggHotbar {
    @Override
    public void applyToPlayer(RealCheggPlayer plr) {
        setBase(plr, CheggHotbar.NotYourTurn);
        setHotbarItem2(plr, CheggItem.seeHand);
        setHotbarItem8(plr, CheggItem.endTurn);
    }

    @Override
    public String getName() {
        return "Turn Base";
    }
}
