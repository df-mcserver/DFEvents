package uk.co.nikodem.dFEvents.Chegg.Data;

import net.kyori.adventure.text.TextComponent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import uk.co.nikodem.dFEvents.Chegg.Builders.CheggMinionBuilder;
import uk.co.nikodem.dFEvents.Chegg.Data.Attacks.CheggAttack;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Lambda.CheggMinionStandardEvent;
import uk.co.nikodem.dFEvents.Chegg.Data.Movements.CheggMovement;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.CheggPlayer;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.QueriedMovementResult;
import uk.co.nikodem.dFEvents.DFEvents;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class CheggMinion {
    public static CheggMinion Villager = new CheggMinionBuilder("Villager", Material.VILLAGER_SPAWN_EGG)
            .setMinionDescription("Acts as the king in chess.")
            .setAbilityDescription("The game ends when this villager dies.")
            .setMovement(CheggMovement.Surrounding_8)
            .setAttack(CheggAttack.Moved_To)
            .setPlaceCost(null)
            .onMove((CheggPlayer plr) -> plr.useMana(1))
            .create();

    public static CheggMinion Zombie = new CheggMinionBuilder("Zombie", Material.ZOMBIE_SPAWN_EGG)
            .setMinionDescription("\"The basic unit.\"")
            .setAbilityDescription("It can move in the 3 spaces infront, and attack in the 4 spaces laterally.")
            .setMovement(CheggMovement.Front_3)
            .setAttack(CheggAttack.Lateral_4)
            .setPlaceCost(1)
            .setAvailable()
            .create();

    public static CheggMinion Creeper = new CheggMinionBuilder("Creeper", Material.CREEPER_SPAWN_EGG)
            .setMinionDescription("An explosive minion, which deals damage to all nearby minions.")
            .setAbilityDescription("It can move in the 8 surrounding spaces, or explode and kill every minion in those spaces.")
            .setMovement(CheggMovement.Surrounding_8)
            .setAttack(CheggAttack.Explosion)
            .setPlaceCost(1)
            .setAvailable()
            .create();

    public static CheggMinion Pig = new CheggMinionBuilder("Pig", Material.PIG_SPAWN_EGG)
            .setMinionDescription("A cheap support minion.")
            .setAbilityDescription("Player draws once when this minion is spawned and again when is killed.")
            .setMovement(CheggMovement.Surrounding_8)
            .setAttack(CheggAttack.None)
            .setPlaceCost(1)
            .setAvailable()
            .create();

    public static CheggMinion[] minions = {
            Villager,
            Zombie,
            Creeper,
            Pig,
    };

    public static CheggMinion[] availableMinions = null;

    private final String name;
    private final Material icon;

    private final TextComponent description;
    private final TextComponent ability;

    private final CheggMovement movement;
    private final CheggAttack attack;

    private final int placeCost;

    private final CheggMinionStandardEvent onRemove;
    private final CheggMinionStandardEvent onPlace;
    private final CheggMinionStandardEvent onMove;

    private final boolean available;

    public CheggMinion(
        String name,
        Material icon,
        Boolean available,
        CheggAttack attack,
        CheggMovement movement,
        String minionDesc,
        String abilityDesc,
        Integer placeCost,
        CheggMinionStandardEvent onRemove,
        CheggMinionStandardEvent onPlace,
        CheggMinionStandardEvent onMove
    ) {
        this.name = name;
        this.icon = icon;
        this.available = available;
        this.attack = attack;
        this.movement = movement;
        this.description = (TextComponent) DFEvents.mm.deserialize(minionDesc);
        this.ability = (TextComponent) DFEvents.mm.deserialize(abilityDesc);
        this.placeCost = placeCost;

        this.onRemove = onRemove;
        this.onPlace = onPlace;
        this.onMove = onMove;
    }

    public static void createAvailableMinions() {
        if (availableMinions == null) {
            List<CheggMinion> list = new ArrayList<>();
            for (CheggMinion minion : minions) {
                if (minion.getAvailable()) {
                    list.add(minion);
                }
            }
            availableMinions = list.toArray(new CheggMinion[]{});
        }
    }

    public Material getIcon() {
        return this.icon;
    }

    public String getName() {
        return this.name;
    }

    public boolean getAvailable() {
        return this.available;
    }

    public CheggAttack getAttack() {
        return this.attack;
    }

    public CheggMovement getMovement() {
        return this.movement;
    }

    public List<TextComponent> getLore() {
        List<TextComponent> lores = new ArrayList<>();
        lores.add(description);
        lores.add(ability);
        return lores;
    }

    public int getPlaceCost() {
        return this.placeCost;
    }

    @Nullable
    public ItemStack toItem() {
        return toItem(false);
    }

    @Nullable
    public ItemStack toItem(boolean noManaCost) {
        ItemStack newItem = new ItemStack(this.icon);
        ItemMeta itemMeta = newItem.getItemMeta();
        if (itemMeta == null) return null;

        String itemName = name;
        if (placeCost > 0 && !noManaCost) { // in case of villager
            itemName += " ("+placeCost+")";
        }
        itemMeta.displayName(DFEvents.mm.deserialize(itemName));

        itemMeta.lore(this.getLore());

        newItem.setItemMeta(itemMeta);
        return newItem;
    }

    @Nullable
    public static CheggMinion toMinion(ItemStack item) {
        CheggMinion result = null;
        for (CheggMinion minion : minions) {
            if (minion.getIcon() == item.getType()) {
                result = minion;
                break;
            }
        }

        return result;
    }

    public void onRemove(CheggPlayer plr) {
        this.onRemove.onRun(plr);
    }

    public void onMove(CheggPlayer plr) {
        this.onMove.onRun(plr);
    }

    public void onPlace(CheggPlayer plr) {
        this.onPlace.onRun(plr);
    }
}
