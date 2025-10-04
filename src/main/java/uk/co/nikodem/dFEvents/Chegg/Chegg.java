package uk.co.nikodem.dFEvents.Chegg;

import org.bukkit.Material;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import uk.co.nikodem.dFEvents.Chegg.Commands.CheggCommand;
import uk.co.nikodem.dFEvents.Chegg.Commands.TabCompletors.CheggSubCommand;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggMinion;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.CheggPlayer;
import uk.co.nikodem.dFEvents.DFEvents;
import uk.co.nikodem.dFEvents.Events.CheggPlayerEvents;

import javax.annotation.Nullable;
import java.util.*;

import static org.bukkit.Bukkit.getServer;

public class Chegg {

    // server implementation of Chegg by gerg
    // i take no credit for the idea - i do take credit for my code ;)
    // https://www.youtube.com/watch?v=ciZCvS2PKNA
    // https://docs.google.com/document/d/1TM736HhNsh2nz8l3L-a6PuWAVxbnBSF__NB7qX7Wdlw/edit?tab=t.0

    private static final List<CheggGame> activeGames = new ArrayList<>();
    private static final HashMap<UUID, CheggPlayer> activePlayers = new HashMap<>();

    // consts (to avoid magic numbers)
    public static final int BOARD_WIDTH = 10; // must be even or else it'll look really weird
    public static final int BOARD_HEIGHT = 8;
    public static final int BOARD_FLOOR_RADIUS = 4;
    public static final int DECK_SIZE = 15;
    public static final int MAX_MANA = 6;
    public static final Material HOVER_MINION = Material.PURPLE_TERRACOTTA;
    public static final Material SELECTED_MINION = Material.PURPLE_CONCRETE;
    public static final Material MOVEMENT_DARK = Material.GREEN_CONCRETE;
    public static final Material MOVEMENT_LIGHT = Material.LIME_CONCRETE_POWDER;
    public static final Material ATTACK_DARK = Material.RED_CONCRETE;
    public static final Material ATTACK_LIGHT = Material.RED_CONCRETE_POWDER;

    // TODO: move config to a yaml file

    // resummonItemFrames dictates whether the item frames that are in play should be teleported, or deleted and summoned again.
    // this is "true" by default, because geyser (Bedrock compatibility layer) doesn't properly handle (item frames) changing after being summoned.
    // however, the teleporting animation (where it moves from one place to another) does not play.
    // TODO: report this to geyser
    public static final boolean resummonItemFrames = true;

    // removeAdjacentBlocksForItemFrames dictates whether the blocks adjacent to item frames are removed before spawning.
    // this is because geyser (Bedrock compatibility layer) doesn't properly handle (item frames) changing after being summoned.
    // it's set to "false" by default because this doesn't work very well, and it doesnt impact your ability to play.
    // there's also a chance that the player can glitch into blocks they're not supposed to when this is enabled.
    // TODO: report this to geyser
    public static final boolean removeAdjacentBlocksForItemFrames = false;

    public static List<CheggGame> getActiveGames() {
        return activeGames;
    }

    public static HashMap<UUID, CheggPlayer> getActivePlayers() {
        return activePlayers;
    }

    @Nullable
    public static CheggPlayer getCheggPlayer(@Nullable Player plr) {
        if (plr != null) {
            return getCheggPlayer(plr.getUniqueId());
        }
        return null;
    }

    @Nullable
    public static CheggPlayer getCheggPlayer(@Nullable UUID uuid) {
        if (uuid != null) {
            return activePlayers.get(uuid);
        }
        return null;
    }

    public static void registerGame(CheggGame game) {
        activeGames.add(game);
    }

    public static void unregisterGame(CheggGame game) {
        activeGames.remove(game);
    }

    public static void registerPlayer(CheggPlayer cheggPlr) {
        activePlayers.put(cheggPlr.getUniqueId(), cheggPlr);
    }

    public static void unregisterPlayer(CheggPlayer cheggPlr) {
        activePlayers.remove(cheggPlr.getUniqueId(), cheggPlr);
    }

    public static void registerEvents(DFEvents plugin) {
        getServer().getPluginManager().registerEvents(new CheggPlayerEvents(), plugin);
    }

    public static void registerCommands(DFEvents plugin) {
        PluginCommand cheggCommand = Objects.requireNonNull(plugin.getServer().getPluginCommand("chegg"));
        cheggCommand.setExecutor(new CheggCommand());
        TabCompleter cheggSubCommands = new CheggSubCommand();
        cheggCommand.setTabCompleter(cheggSubCommands);
    }

    public static void serverStart(DFEvents plugin) {
        CheggMinion.createAvailableMinions();

        registerEvents(plugin);
        registerCommands(plugin);
    }

    public static void serverEnd() {
        CheggGame.ServerClosing();
    }
}
