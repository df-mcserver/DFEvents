package uk.co.nikodem.dFEvents.Chegg.Builders;

import uk.co.nikodem.dFEvents.Chegg.Data.CheggBoard;
import uk.co.nikodem.dFEvents.Chegg.Data.CheggGame;
import uk.co.nikodem.dFEvents.Chegg.Data.Players.CheggPlayer;

import javax.annotation.Nullable;

public class CheggGameBuilder {
    private CheggBoard board;
    private CheggPlayer plr1;
    private CheggPlayer plr2;

    public CheggGameBuilder setPlayer1(CheggPlayer player) {
        this.plr1 = player;
        return this;
    }

    public CheggGameBuilder setPlayer2(CheggPlayer player) {
        this.plr2 = player;
        return this;
    }

    public CheggGameBuilder setBoard(CheggBoard board) {
        this.board = board;
        return this;
    }

    @Nullable
    public CheggPlayer getPlayer1() {
        return this.plr1;
    }

    @Nullable
    public CheggPlayer getPlayer2() {
        return this.plr2;
    }

    @Nullable
    public CheggBoard getBoard() {
        return this.board;
    }

    @Nullable
    public CheggGame create() {
        if (plr1 == null || plr2 == null) return null;

        return new CheggGame(plr1, plr2);
    }
}
