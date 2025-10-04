package uk.co.nikodem.dFEvents.Chegg.Data.Movements;

import org.bukkit.Location;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.MovementType;

import java.util.List;

public class Away_2_Lateral_4 implements CheggMovement {
    @Override
    public String getName() {
        return "Away 2 Lateral 4";
    }

    @Override
    public MovementType getMovementType() {
        return MovementType.Independent;
    }

    @Override
    public List<Location> getMovementLocations(CheggGame game, Location origin) {
        return List.of();
    }
}
