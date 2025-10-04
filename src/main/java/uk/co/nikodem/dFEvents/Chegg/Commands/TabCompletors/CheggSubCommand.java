package uk.co.nikodem.dFEvents.Chegg.Commands.TabCompletors;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import uk.co.nikodem.dFEvents.Chegg.Chegg;
import uk.co.nikodem.dFEvents.Chegg.Commands.CheggCommand;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggBoard;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.CheggPlayer;

import java.util.ArrayList;
import java.util.List;

public class CheggSubCommand implements TabCompleter {
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if (strings.length == 1) {
            List<String> subCommands = new ArrayList<>();
            subCommands.add("forfeit");
            subCommands.add("build");
            subCommands.add("setPlayer1");
            subCommands.add("setPlayer2");
            subCommands.add("setBoard");
            subCommands.add("runBuild");
            subCommands.add("deleteBuild");
            subCommands.add("startAiGame");
            subCommands.add("startPlrGame");
            subCommands.add("boards");
            return subCommands;
        } else if (strings.length == 2) {
            String subCommand = strings[0];

            if (subCommand.equals("setPlayer1")
            || subCommand.equals("setPlayer2")) {
                boolean sendSuggestions = false;
                if (commandSender instanceof Player plr) {
                    if (CheggCommand.getPlayerBuilds().get(plr) != null) {
                        sendSuggestions = true;
                    }
                } else {
                    sendSuggestions = true;
                }
                if (sendSuggestions) {
                    List<String> suggestions = new ArrayList<>();

                    suggestions.add("AI");

                    for (Player plr : Bukkit.getOnlinePlayers()) {
                        CheggPlayer cheggPlayer = Chegg.getCheggPlayer(plr);
                        if (cheggPlayer != null) {
                            if (!cheggPlayer.inGame()) suggestions.add(plr.getName());
                        }
                    }

                    return suggestions;
                }
            } else if (subCommand.equals("setBoard")) {
                boolean sendSuggestions = false;
                if (commandSender instanceof Player plr) {
                    if (CheggCommand.getPlayerBuilds().get(plr) != null) {
                        sendSuggestions = true;
                    }
                } else {
                    sendSuggestions = true;
                }
                if (sendSuggestions) {
                    List<String> suggestions = new ArrayList<>();

                    for (CheggBoard board : CheggBoard.boards) {
                        suggestions.add(board.getName());
                    }

                    return suggestions;
                }
            } else if (subCommand.equals("startPlrGame")) {
                List<String> suggestions = new ArrayList<>();

                for (Player plr : Bukkit.getOnlinePlayers()) {
                    CheggPlayer cheggPlayer = Chegg.getCheggPlayer(plr);
                    if (cheggPlayer != null) {
                        if (!cheggPlayer.inGame()) suggestions.add(plr.getName());
                    }
                }

                return suggestions;
            }
        }
        return List.of();
    }
}
