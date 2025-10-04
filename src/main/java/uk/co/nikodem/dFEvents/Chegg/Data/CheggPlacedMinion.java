package uk.co.nikodem.dFEvents.Chegg.Data;

import org.bukkit.Location;
import org.bukkit.entity.ItemFrame;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.CheggPlayer;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.QueriedMovementResult;

import java.util.List;

public class CheggPlacedMinion {
    private final CheggPlayer owner;
    private final CheggMinion minion;
    private ItemFrame itemFrame;
    private Location loc;

    public CheggPlacedMinion(CheggMinion minion, CheggPlayer player, ItemFrame frame) {
        this.owner = player;
        this.minion = minion;
        this.itemFrame = frame;
    }

    public CheggPlayer getOwner() {
        return this.owner;
    }

    public CheggMinion getMinion() {
        return this.minion;
    }

    public ItemFrame getItemFrame() {
        return this.itemFrame;
    }

    public Location getLocation() {
        return this.loc;
    }

    public void setLocation(Location location) {
        this.loc = location;
    }

    public void reassignItemFrame(ItemFrame frame) {this.itemFrame = frame;}

    public QueriedMovementResult queryMovementResult(CheggPlacedMinion minion, CheggGame game, Location origin) {
        List<Location> moveSpace = getMinion().getMovement().getMovementLocations(game, origin);
        List<Location> attackSpace = getMinion().getAttack().getAttackLocations(minion, game, origin);
        return new QueriedMovementResult(
                this,
                moveSpace,
                attackSpace
        );
    }
}
