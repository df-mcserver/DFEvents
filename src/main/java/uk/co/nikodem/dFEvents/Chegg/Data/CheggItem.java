package uk.co.nikodem.dFEvents.Chegg.Data;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import uk.co.nikodem.dFEvents.Chegg.Builders.CheggItemBuilder;
import uk.co.nikodem.dFEvents.DFEvents;

import java.util.List;

public class CheggItem {
    public static CheggItem forfeit = new CheggItemBuilder(Material.BARRIER, "forfeit")
            .setDisplayName("<red>Forfeit</red>")
            .setCustomId(69420)
            .create();

    public static CheggItem blank = new CheggItemBuilder(Material.LIGHT_GRAY_STAINED_GLASS_PANE, "blank")
            .setDisplayName("<red></red>")
            .setCustomId(8008)
            .create();

    public static CheggItem moveArrow = new CheggItemBuilder(Material.ARROW, "move")
            .setDisplayName("<green>Move</green>")
            .create();

    public static CheggItem attackButton = new CheggItemBuilder(Material.DIAMOND_SWORD, "attack")
            .setDisplayName("<red>Attack</red>")
            .create();

    public static CheggItem back = new CheggItemBuilder(Material.RED_DYE, "back")
            .setDisplayName("<red>Back</red>")
            .create();

    public static CheggItem seeHand = new CheggItemBuilder(Material.STRUCTURE_VOID, "seeHand")
            .setDisplayName("<blue>See hand</blue>")
            .create();

    public static CheggItem endTurn = new CheggItemBuilder(Material.WIND_CHARGE, "endTurn")
            .setDisplayName("<green>End turn</green>")
            .setCustomId(123)
            .create();

    private final Material base;
    private final String id;
    private final Integer customId;
    private final Component name;
    private final List<Component> lores;
    private final Integer amount;

    public CheggItem(
            String id,
            Component displayName,
            List<Component> lores,
            Integer customId,
            Integer amount,
            Material base
    ) {
        this.id = id;
        this.customId = customId;
        this.name = displayName;
        this.lores = lores;
        this.base = base;
        this.amount = amount;
    }

    public ItemStack toItem() {
        ItemStack i = new ItemStack(base);
        ItemMeta m = i.getItemMeta();
        if (m == null) return null;
        if (this.customId != null) m.setCustomModelData(customId);
        if (this.amount != null) i.setAmount(this.amount);
        if (!this.lores.isEmpty()) {
            m.lore(lores);
        }
        m.displayName(this.name == null ? DFEvents.mm.deserialize(this.id) : this.name);
        i.setItemMeta(m);
        return i;
    }

    public boolean isSimilar(ItemStack i) {
        if (i.getType() != base) return false;
        ItemMeta m = i.getItemMeta();
        if (m == null) return false;
        if (m.hasLore()) {
            if (m.lore() == this.lores) return true;
        }
        if (m.displayName() == this.name) return true;
        if (m.hasCustomModelData() && this.customId != null) {
            if (m.getCustomModelData() == this.customId) return true;
        }
        return false;
    }
}
