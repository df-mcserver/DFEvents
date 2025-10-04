package uk.co.nikodem.dFEvents.Chegg.Commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import uk.co.nikodem.dFEvents.Chegg.Builders.CheggGameBuilder;
import uk.co.nikodem.dFEvents.Chegg.Chegg;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggBoard;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.CheggPlayer;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.AICheggPlayer;

import java.util.HashMap;
import java.util.Objects;

public class CheggCommand implements CommandExecutor {

    private static final HashMap<Player, CheggGameBuilder> playerBuilds = new HashMap<>();

    public static HashMap<Player, CheggGameBuilder> getPlayerBuilds() {
        return playerBuilds;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if (strings.length < 1) {
            // no args
            commandSender.sendMessage("Chegg (A DFEvents event)");
            commandSender.sendMessage("use /chegg startAiGame to start a chegg game against AI!");
            commandSender.sendMessage("use /chegg startPlrGame {player} to start a chegg game against a player!");
            return true;
        }

        String subcommand = strings[0];

        switch (subcommand) {
            case "forfeit" -> {
                return forfeit(commandSender);
            }

            case "build" -> {
                return build(commandSender);
            }

            case "setPlayer1" -> {
                return setPlayer(commandSender, strings, 1, "setPlayer1");
            }

            case "setPlayer2" -> {
                return setPlayer(commandSender, strings, 2, "setPlayer2");
            }

            case "setBoard" -> {
                return setBoard(commandSender, strings);
            }

            case "runBuild" -> {
                return runBuild(commandSender);
            }

            case "deleteBuild" -> {
                return deleteBuild(commandSender);
            }

            case "boards" -> {
                return boards(commandSender);
            }

            case "startAiGame" -> {
                return startAiGame(commandSender);
            }

            case "startPlrGame" -> {
                return startPlrGame(commandSender, strings);
            }

            default -> {
                commandSender.sendMessage("Invalid subcommand!");
                return true;
            }
        }
    }

    public boolean forfeit(CommandSender sender) {
        if (sender instanceof Player plr) {
            CheggPlayer cheggPlayer = Chegg.getCheggPlayer(plr);

            if (cheggPlayer == null) {
                sender.sendMessage("Not in a game!");
                return true;
            }

            CheggGame game = cheggPlayer.getGame();

            if (game == null) {
                sender.sendMessage("Not in a game!");
                return true;
            }

            cheggPlayer.setForfeited();
            game.endTurn(cheggPlayer);
            sender.sendMessage("Forfeited");
            return true;
        }
        return true;
    }

    public boolean build(CommandSender commandSender) {
        if (commandSender instanceof Player plr) {
            if (playerBuilds.get(plr) != null) {
                CheggGameBuilder builder = playerBuilds.get(plr);

                CheggPlayer player1 = builder.getPlayer1();
                CheggPlayer player2 = builder.getPlayer2();
                CheggBoard board = builder.getBoard();

                String player1Text;
                String player2Text;
                String boardText;

                if (player1 != null) {
                    player1Text = "Player 1: "+player1.getName()+(player1 instanceof AICheggPlayer ? " (AI)" : "");
                } else {
                    player1Text = "Player 1: Unassigned";
                }

                if (player2 != null) {
                    player2Text = "Player 2: "+player2.getName()+(player2 instanceof AICheggPlayer ? " (AI)" : "");
                } else {
                    player2Text = "Player 2: Unassigned";
                }

                if (board != null) {
                    boardText = "Board: "+board.getName();
                } else {
                    boardText = "Board: Unassigned";
                }

                commandSender.sendMessage("CheggGame config:");
                commandSender.sendMessage(player1Text);
                commandSender.sendMessage(player2Text);
                commandSender.sendMessage(boardText);
                commandSender.sendMessage("run /chegg runBuild to run this game!");
            } else {
                CheggGameBuilder newBuilder = new CheggGameBuilder();
                playerBuilds.put(plr, newBuilder);
                commandSender.sendMessage("Started new game build!");
            }
        } else {
            commandSender.sendMessage("Not a player");
        }
        return true;
    }

    public boolean setPlayer(CommandSender commandSender, String[] strings, int playerNumber, String commandName) {
        if (commandSender instanceof Player plr) {
            if (playerBuilds.get(plr) != null) {
                CheggGameBuilder builder = playerBuilds.get(plr);
                if (strings.length == 2) {
                    // subCommand == 1
                    // arg == 2

                    String name = strings[1];
                    CheggPlayer player = null;

                    if (Objects.equals(name, "AI")) {
                        player = new AICheggPlayer();
                    } else {
                        for (Player aPlr : Bukkit.getOnlinePlayers()) {
                            if (aPlr.getName().equals(name)) {
                                player = Chegg.getCheggPlayer(aPlr);
                                break;
                            }
                        }
                    }

                    if (player == null) {
                        commandSender.sendMessage("Invalid player!");
                    } else {
                        if (player.inGame()) {
                            commandSender.sendMessage("Player is already in a game!");
                        } else if (player == builder.getPlayer1()
                        || player == builder.getPlayer2()) {
                            commandSender.sendMessage("This player has already been assigned to this game!");
                        } else {
                            if (playerNumber == 1) {
                                builder.setPlayer1(player);
                            } else {
                                builder.setPlayer2(player);
                            }

                            commandSender.sendMessage("Set player "+playerNumber+" to "+player.getName()+(player instanceof AICheggPlayer ? " (AI)" : ""));
                        }
                    }
                } else {
                    commandSender.sendMessage("Invalid command! /chegg "+commandName+" {playername/\"AI\"}");
                }
            } else {
                commandSender.sendMessage("Not currently building a game!");
            }
        } else {
            commandSender.sendMessage("Not a player");
        }
        return true;
    }

    public boolean setBoard(CommandSender commandSender, String[] strings) {
        if (commandSender instanceof Player plr) {
            if (playerBuilds.get(plr) != null) {
                CheggGameBuilder builder = playerBuilds.get(plr);

                if (strings.length == 2) {
                    String boardName = strings[1];

                    CheggBoard board = null;
                    for (CheggBoard b : CheggBoard.boards) {
                        if (Objects.equals(b.getName(), boardName)) {
                            board = b;
                            break;
                        }
                    }

                    if (board == null) {
                        commandSender.sendMessage("Invalid board name! Run /chegg boards to see all available boards!");
                    } else {
                        builder.setBoard(board);

                        commandSender.sendMessage("Set board to "+boardName);
                    }
                } else {
                    commandSender.sendMessage("Invalid command! /chegg setBoard {boardname}");
                }
            } else {
                commandSender.sendMessage("Not currently building a game!");
            }
        } else {
            commandSender.sendMessage("Not a player");
        }
        return true;
    }

    public boolean boards(CommandSender commandSender) {
        commandSender.sendMessage("Available chegg boards:");
        for (CheggBoard board : CheggBoard.boards) {
            commandSender.sendMessage(board.getName());
        }
        return true;
    }

    public boolean deleteBuild(CommandSender commandSender) {
        if (commandSender instanceof Player plr) {
            if (playerBuilds.get(plr) != null) {
                playerBuilds.remove(plr);
                commandSender.sendMessage("Deleted build.");
            } else {
                commandSender.sendMessage("Not currently building a game!");
            }
        } else {
            commandSender.sendMessage("Not a player");
        }
        return true;
    }

    public boolean runBuild(CommandSender commandSender) {
        if (commandSender instanceof Player plr) {
            if (playerBuilds.get(plr) != null) {
                commandSender.sendMessage("Building game...");
                CheggGameBuilder builder = playerBuilds.get(plr);

                CheggBoard board = builder.getBoard();

                if (builder.getPlayer1() == null || builder.getPlayer2() == null) {
                    commandSender.sendMessage("Build failed! Players incorrectly assigned!");
                    return true;
                }

                if (builder.getPlayer1().inGame()) {
                    commandSender.sendMessage("Build failed! Player 1 ("+builder.getPlayer1().getName()+") is already in a game!");
                    return true;
                }

                if (builder.getPlayer2().inGame()) {
                    commandSender.sendMessage("Build failed! Player 2 ("+builder.getPlayer1().getName()+") is already in a game!");
                    return true;
                }

                if (board == null) {
                    int rand = (int)(Math.random() * CheggBoard.boards.length);
                    board = CheggBoard.boards[rand];
                    commandSender.sendMessage("Note: Board was unassigned, using random board "+board.getName()+"!");
                }

                CheggGame game = builder.create();
                if (game == null) {
                    commandSender.sendMessage("Build failed!");
                    return true;
                }

                game.createBoard(board, plr.getLocation());

                game.startGame();
                playerBuilds.remove(plr);

                commandSender.sendMessage("Game successfully built!");
            } else {
                commandSender.sendMessage("Not currently building a game!");
            }
        } else {
            commandSender.sendMessage("Not a player");
        }
        return true;
    }

    public boolean startAiGame(CommandSender commandSender) {
        if (commandSender instanceof Player plr) {
            CheggPlayer cheggPlayer = Chegg.getCheggPlayer(plr);
            if (cheggPlayer != null) {
                if (cheggPlayer.inGame()) {
                    commandSender.sendMessage("Already in a game");
                }

                CheggGame game = new CheggGame(cheggPlayer, new AICheggPlayer());
                int rand = (int)(Math.random() * CheggBoard.boards.length);
                CheggBoard board = CheggBoard.boards[rand];

                game.createBoard(board, plr.getLocation());

                game.startGame();
            } else {
                commandSender.sendMessage("Not a player");
            }
        } else {
            commandSender.sendMessage("Not a player");
        }
        return true;
    }

    public boolean startPlrGame(CommandSender commandSender, String[] strings) {
        if (commandSender instanceof Player plr) {
            CheggPlayer cheggPlayer = Chegg.getCheggPlayer(plr);
            if (cheggPlayer != null) {
                if (cheggPlayer.inGame()) {
                    commandSender.sendMessage("Already in a game!");
                }

                if (strings.length == 2) {
                    String oppName = strings[1];

                    Player oppPlr = null;
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (p.getName().equals(oppName)) {
                            oppPlr = p;
                        }
                    }

                    if (oppPlr == null) {
                        commandSender.sendMessage("Player given is not a player!");
                        return true;
                    }

                    if (oppPlr == plr) {
                        commandSender.sendMessage("You cannot play a game against yourself!");
                        return true;
                    }

                    CheggPlayer cheggOpp = Chegg.getCheggPlayer(oppPlr);

                    if (cheggOpp == null) {
                        commandSender.sendMessage("Player given is not a player!");
                        return true;
                    }

                    if (cheggOpp.inGame()) {
                        commandSender.sendMessage("Player given is already in a game!");
                        return true;
                    }

                    CheggGame game = new CheggGame(cheggPlayer, cheggOpp);
                    int rand = (int)(Math.random() * CheggBoard.boards.length);
                    CheggBoard board = CheggBoard.boards[rand];

                    game.createBoard(board, plr.getLocation());

                    game.startGame();
                } else {
                    commandSender.sendMessage("Invalid command! /chegg setPlrGame {player}");
                }
            } else {
                commandSender.sendMessage("Not a player");
            }
        } else {
            commandSender.sendMessage("Not a player");
        }
        return true;
    }
}
