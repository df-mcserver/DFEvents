package uk.co.nikodem.dFEvents.Chegg.Data.Util;

import org.bukkit.Location;
import org.bukkit.block.Block;
import uk.co.nikodem.dFEvents.Chegg.Data.Attacks.CheggAttack;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggPlacedMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Movements.CheggMovement;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.OverlapType;

import java.util.ArrayList;
import java.util.List;

public class QueriedMovementResult {
    private final CheggPlacedMinion minion;
    private final List<Location> possibleMoveSpaces;
    private final List<Location> possibleAttackSpaces;

    public QueriedMovementResult(
            CheggPlacedMinion minion,
            List<Location> moveSpaces,
            List<Location> attackSpaces
    ) {
        this.minion = minion;
        this.possibleMoveSpaces = moveSpaces;
        this.possibleAttackSpaces = attackSpaces;
    }

    private List<Location> removeOverlaps(List<Location> base, List<Location> blacklist) {
        List<Location> res = new ArrayList<>();

        for (Location loca : base) {
            for (Location locb : blacklist) {
                if (!loca.equals(locb)) {
                    res.add(loca);
                }
            }
        }

        return res;
    }

    private List<Location> onlyOverlaps(List<Location> base, List<Location> whitelist) {
        List<Location> res = new ArrayList<>();

        for (Location loca : base) {
            for (Location locb : whitelist) {
                if (loca.equals(locb)) {
                    res.add(loca);
                }
            }
        }

        return res;
    }

    private List<Block> toBlockList(List<Location> locationList) {
        List<Block> res = new ArrayList<>();

        for (Location loc : locationList) {
            res.add(loc.getBlock());
        }

        return res;
    }

    private List<Location> toLocationList(List<Block> blockList) {
        List<Location> res = new ArrayList<>();

        for (Block b : blockList) {
            res.add(b.getLocation());
        }

        return res;
    }

    public CheggPlacedMinion getPlacedMinion() {
        return this.minion;
    }

    public CheggMovement getMovement() {
        return this.minion.getMinion().getMovement();
    }

    public CheggAttack getAttack() {
        return this.minion.getMinion().getAttack();
    }

    public List<Location> getPossibleMoveSpaces() {
        return this.possibleMoveSpaces;
    }

    public List<Block> getBlockPossibleMoveSpaces() {
        return toBlockList(getPossibleMoveSpaces());
    }

    public List<Location> getPossibleMoveSpaces(OverlapType overlapType) {
        return overlapType == OverlapType.Base ? this.possibleMoveSpaces :
                overlapType == OverlapType.OnlyOverlaps ? onlyOverlaps(this.possibleMoveSpaces, this.possibleAttackSpaces) :
                        overlapType == OverlapType.WithoutOverlaps ? removeOverlaps(this.possibleMoveSpaces, this.possibleAttackSpaces) : this.possibleMoveSpaces;
    }

    public List<Block> getBlockPossibleMoveSpaces(OverlapType overlapType) {
        return toBlockList(getPossibleMoveSpaces(overlapType));
    }

    public List<Location> getPossibleAttackSpaces() {
        return this.possibleAttackSpaces;
    }

    public List<Block> getBlockPossibleAttackSpaces() {
        return toBlockList(getPossibleAttackSpaces());
    }

    public List<Location> getPossibleAttackSpaces(OverlapType overlapType) {
        return overlapType == OverlapType.Base ? this.possibleAttackSpaces :
                overlapType == OverlapType.OnlyOverlaps ? onlyOverlaps(this.possibleAttackSpaces, this.possibleMoveSpaces) :
                        overlapType == OverlapType.WithoutOverlaps ? removeOverlaps(this.possibleAttackSpaces, this.possibleMoveSpaces) : this.possibleAttackSpaces;
    }

    public List<Block> getBlockPossibleAttackSpaces(OverlapType overlapType) {
        return toBlockList(getPossibleAttackSpaces(overlapType));
    }
}
