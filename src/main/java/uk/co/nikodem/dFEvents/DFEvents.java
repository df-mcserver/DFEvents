package uk.co.nikodem.dFEvents;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.plugin.java.JavaPlugin;
import uk.co.nikodem.dFEvents.Chegg.Chegg;

public final class DFEvents extends JavaPlugin {

    public static DFEvents plugin;
    public static MiniMessage mm = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;

        Chegg.serverStart(this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic

        Chegg.serverEnd();
    }
}
