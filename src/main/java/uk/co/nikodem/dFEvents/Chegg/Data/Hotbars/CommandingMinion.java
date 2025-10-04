package uk.co.nikodem.dFEvents.Chegg.Data.Hotbars;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import uk.co.nikodem.dFEvents.Chegg.Chegg;
import uk.co.nikodem.dFEvents.Chegg.Data.*;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.AttackType;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.GameState;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.MovementType;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.Enums.PlacingResult;
import uk.co.nikodem.dFEvents.Chegg.Data.Movements.CheggMovement;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.RealCheggPlayer;
import uk.co.nikodem.dFEvents.Chegg.Data.Util.QueriedMovementResult;

import java.util.ArrayList;
import java.util.List;

public class CommandingMinion implements CheggHotbar {
    @Override
    public void applyToPlayer(RealCheggPlayer plr) {
        clearInventory(plr);
        setSelected(plr, 0);

        CheggGame game = plr.getGame();
        if (game == null) return;
        CheggPlacedMinion placedMinion = game.getMinionAtLocation(plr.getSelectedMinion());

        if (placedMinion == null) return;

        MovementType movementType = placedMinion.getMinion().getMovement().getMovementType();
        AttackType attackType = placedMinion.getMinion().getAttack().getAttackType();

        CheggItem[] buttons = {null, null, null};

        int index = 0;

        if (movementType == MovementType.Independent) {
            buttons[index] = CheggItem.moveArrow;
            index++;
        }

        if (attackType == AttackType.Independent) {
            buttons[index] = CheggItem.attackButton;
            index++;
        }

        buttons[index] = CheggItem.back;

        setHotbarItem2(plr, buttons[0]);
        setHotbarItem3(plr, buttons[1]);
        setHotbarItem4(plr, buttons[2]);
    }

    @Override
    public void onInteract(RealCheggPlayer plr, Location point) {
        CheggGame game = plr.getGame();
        ItemStack item = plr.getPlayer().getInventory().getItemInMainHand();
        if (game == null) return;
        if (CheggItem.back.isSimilar(item)) {
            plr.setSelectedMinion(null);
            plr.setLastWasMinion(false);
            plr.setMovementResult(null);
            List<Block> blocks = plr.getLastChanged();
            if (blocks != null) {
                for (Block b : blocks) {
                    game.setBlockBackToOriginal(b);
                }
            }
            plr.setLastChanged(null);
            if (game.getGameState() == GameState.PlacingVillagers) {
                plr.setHotbar(CheggHotbar.VillagerPlace);
            } else {
                plr.setHotbar(CheggHotbar.TurnBase);
            }
        } else if (CheggItem.moveArrow.isSimilar(item)) {
            if (point != null) {
                Location minionLocation = plr.getSelectedMinion();
                CheggPlacedMinion placedMinion = game.getMinionAtLocation(minionLocation);

                if (placedMinion == null) return;

                CheggMinion minion = placedMinion.getMinion();

                if (minion == null) return;

                if (minion.getMovement().locationFitsMovement(game, plr.getSelectedMinion(), point)) {
                    PlacingResult res = game.attemptMoveMinion(placedMinion, point);

                    if (res == PlacingResult.Successful) {
                        for (Block b : plr.getLastChanged()) {
                            game.setBlockBackToOriginal(b);
                        }

                        plr.setSelectedMinion(null);
                        plr.setLastWasMinion(false);
                        plr.setLastChanged(null);

                        if (game.getGameState() == GameState.PlacingVillagers) {

                        } else {
                            plr.setHotbar(CheggHotbar.TurnBase);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onMoveSelection(RealCheggPlayer plr, int newSlot) {
        CheggGame game = plr.getGame();
        if (game == null) return;

        PlayerInventory inv = plr.getPlayer().getInventory();

        List<Block> changes = new ArrayList<>();

        Block base = plr.getLastLooked().getBlock();
        base.setType(Chegg.SELECTED_MINION);
        changes.add(base);
        plr.setLastChanged(changes);

        ItemStack newItem = inv.getItem(newSlot);

        if (newItem == null) return;

        if (CheggItem.moveArrow.isSimilar(newItem)) {
            // movement
            QueriedMovementResult res = plr.getMovementResult();

            List<Block> blocks = res.getBlockPossibleMoveSpaces();
            List<Block> attackBlocks = new ArrayList<>();

            for (Block b : blocks) {
                CheggBoard.TileType type = game.getBlockType(b);
                if (type == CheggBoard.TileType.Dark) {
                    b.setType(Chegg.MOVEMENT_DARK);
                } else if (type == CheggBoard.TileType.Light) {
                    b.setType(Chegg.MOVEMENT_LIGHT);
                }
            }

            if (res.getAttack().getAttackType() == AttackType.Submissive) {
                attackBlocks = res.getBlockPossibleAttackSpaces();

                for (Block b : attackBlocks) {
                    CheggBoard.TileType type = game.getBlockType(b);
                    if (type == CheggBoard.TileType.Dark) {
                        b.setType(Chegg.ATTACK_DARK);
                    } else if (type == CheggBoard.TileType.Light) {
                        b.setType(Chegg.ATTACK_LIGHT);
                    }
                }
            }

            changes.addAll(blocks);
            changes.addAll(attackBlocks);
        } else if (CheggItem.attackButton.isSimilar(newItem)) {
            // attack
            QueriedMovementResult res = plr.getMovementResult();

            List<Block> blocks = res.getBlockPossibleAttackSpaces();

            for (Block b : blocks) {
                CheggBoard.TileType type = game.getBlockType(b);
                if (type == CheggBoard.TileType.Dark) {
                    b.setType(Chegg.ATTACK_DARK);
                } else if (type == CheggBoard.TileType.Light) {
                    b.setType(Chegg.ATTACK_LIGHT);
                }
            }

            changes.addAll(blocks);
        }

        plr.setLastChanged(changes);
    }

    @Override
    public String getName() {
        return "Commanding Minion";
    }
}
