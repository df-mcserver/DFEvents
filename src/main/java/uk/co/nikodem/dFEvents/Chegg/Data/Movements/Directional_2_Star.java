package uk.co.nikodem.dFEvents.Chegg.Data.Movements;

import org.bukkit.Location;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.MovementType;

import java.util.List;

public class Directional_2_Star implements CheggMovement {
    @Override
    public String getName() {
        return "Directional 2 Star";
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
