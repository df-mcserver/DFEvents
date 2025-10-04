package uk.co.nikodem.dFEvents.Chegg.Builders;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggItem;
import uk.co.nikodem.dFEvents.DFEvents;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class CheggItemBuilder {
    private final Material base;
    private Component displayName;
    private Integer customID;
    private final String id;
    private Integer amount;
    private List<Component> lores = new ArrayList<>();

    public CheggItemBuilder(Material base, String id) {
        this.base = base;
        this.id = id;
    }

    public CheggItemBuilder setDisplayName(String name) {
        this.displayName = DFEvents.mm.deserialize(name);
        return this;
    }

    public CheggItemBuilder setDisplayName(Component name) {
        this.displayName = name;
        return this;
    }

    public CheggItemBuilder setAmount(int amnt) {
        this.amount = amnt;
        return this;
    }

    public CheggItemBuilder setCustomId(int id) {
        this.customID = id;
        return this;
    }

    public CheggItemBuilder setLore(List<Component> lores) {
        this.lores = lores;
        return this;
    }

    public CheggItemBuilder addLore(Component lore) {
        this.lores.add(lore);
        return this;
    }

    public CheggItemBuilder addLore(String lore) {
        this.lores.add(DFEvents.mm.deserialize(lore));
        return this;
    }

    @Nullable
    public CheggItem create() {
        return new CheggItem(
                id,
                displayName,
                lores,
                customID,
                amount,
                base
        );
    }
}
