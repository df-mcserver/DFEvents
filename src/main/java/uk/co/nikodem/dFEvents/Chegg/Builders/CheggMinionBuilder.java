package uk.co.nikodem.dFEvents.Chegg.Builders;

import org.bukkit.Material;
import uk.co.nikodem.dFEvents.Chegg.Data.Attacks.CheggAttack;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Lambda.CheggMinionStandardEvent;
import uk.co.nikodem.dFEvents.Chegg.Data.Movements.CheggMovement;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.CheggPlayer;

import javax.annotation.Nullable;

public class CheggMinionBuilder {

    private final String name;
    private final Material icon;

    private String minionDesc = null;
    private String abilityDesc = null;

    private Integer baseMoveCost = null;
    private Integer placeCost = null;

    private CheggMovement movement = null;
    private CheggAttack attack = null;

    private Boolean available = false;

    private CheggMinionStandardEvent onPlace;
    private CheggMinionStandardEvent onRemove;
    private CheggMinionStandardEvent onMove;


    public CheggMinionBuilder(String name, Material icon) {
        this.name = name;
        this.icon = icon;
    }

    public CheggMinionBuilder setAvailable(boolean available) {
        this.available = available;
        return this;
    }

    public CheggMinionBuilder setAvailable() {
        return setAvailable(true);
    }

    public CheggMinionBuilder setMovement(CheggMovement movement) {
        this.movement = movement;
        return this;
    }

    public CheggMinionBuilder setAttack(CheggAttack attack) {
        this.attack = attack;
        return this;
    }

    public CheggMinionBuilder setMinionDescription(String minionDescription) {
        this.minionDesc = minionDescription;
        return this;
    }

    public CheggMinionBuilder setAbilityDescription(String abilityDescription) {
        this.abilityDesc = abilityDescription;
        return this;
    }

    public CheggMinionBuilder setBaseMoveCost(@Nullable Integer cost) {
        if (cost != null) if (cost > 6) return null;

        this.baseMoveCost = cost;
        return this;
    }

    public CheggMinionBuilder setPlaceCost(@Nullable Integer cost) {
        if (cost != null) if (cost > 6) return null;

        this.placeCost = cost;
        return this;
    }

    public CheggMinionBuilder onRemove(CheggMinionStandardEvent event) {
        this.onRemove = event;
        return this;
    }

    public CheggMinionBuilder onPlace(CheggMinionStandardEvent event) {
        this.onPlace = event;
        return this;
    }

    public CheggMinionBuilder onMove(CheggMinionStandardEvent event) {
        this.onMove = event;
        return this;
    }

    public CheggMinion create() {
        return new CheggMinion(
                name,
                icon,
                available,
                attack == null ? CheggAttack.None : attack,
                movement == null ? CheggMovement.Surrounding_8 : movement,
                minionDesc == null ? "" : minionDesc,
                abilityDesc == null ? "" : abilityDesc,
                baseMoveCost == null ? 0 : baseMoveCost,
                onRemove == null ? (CheggPlayer plr) -> {} : onRemove,
                onPlace == null ? (CheggPlayer plr) -> {} : onPlace,
                onMove == null ? (CheggPlayer plr) -> {} : onMove
        );
    }
}
