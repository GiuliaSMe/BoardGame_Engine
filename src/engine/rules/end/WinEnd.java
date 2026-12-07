package engine.rules.end;

import engine.board.Board;
import engine.core.Player;
import engine.rules.win.WinCondition;

//a partida termina quando alguém vence (usa uma WinCondition por composição)
public class WinEnd implements EndCondition {

    private WinCondition win;

    public WinEnd(WinCondition win){
        this.win = win;
    }

    @Override
    public boolean isGameOver(Board board, Player[] players){
        return win.getWinner(board, players) != null;
    }
}