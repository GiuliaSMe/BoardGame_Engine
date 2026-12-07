package engine.rules.win;

import java.util.HashSet;
import java.util.Set;

import engine.board.Board;
import engine.core.Piece;
import engine.core.Player;
import engine.core.Position;

//vence quem for o único jogador que ainda tem peças no tabuleiro
public class EliminationWin implements WinCondition {

    @Override public Player getWinner(Board board, Player[] players){
        Set<Player> withPieces = new HashSet<>();

        for (int r = 0; r < board.getRows(); r++){
            for (int c = 0; c < board.getColumns(); c++){
                Piece piece = board.getPiece(new Position(r, c));
                if (piece != null){withPieces.add(piece.getPlayer());}
            }
        }

        //exatamente um jogador com peças = venceu; 0 ou 2+ = ninguém venceu ainda
        if (withPieces.size() == 1){return withPieces.iterator().next();}
        return null;
    }
}