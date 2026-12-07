package engine.rules.capture;

import java.util.List;

import engine.board.Board;
import engine.core.Piece;
import engine.core.Player;
import engine.core.Position;
import engine.movement.Movement;
import engine.movement.PieceMovement;
import engine.rules.paths.DiagonalPath;

//Damas: captura simples e opcional
//MAN captura pulando 1 peça adversária (2 casas), para frente ou para trás
//KING captura uma peça adversária no caminho, a qualquer distância
public class DraughtsCapture implements CaptureRule{

    @Override public boolean isValid(Board board, Movement move, Player player){
        if (!(move instanceof PieceMovement)){return false;}
        Position from = ((PieceMovement) move).getFrom();
        Position to = ((PieceMovement) move).getTo();

        if (!board.cellExists(from) || !board.cellExists(to)){return false;}

        Piece piece = board.getPiece(from);
        if (piece == null || piece.getPlayer() != player){return false;}
        if (board.isCellOcupied(to)){return false;}

        int dRow = to.getRow() - from.getRow();
        int dColumn = to.getColumn() - from.getColumn();
        if (dRow == 0 || Math.abs(dRow) != Math.abs(dColumn)){return false;}

        List<Position> between = DiagonalPath.occupiedBetween(board, from, to);
        if (between.size() != 1){return false;}
        if (board.getPiece(between.get(0)).getPlayer() == player){return false;} //tem que ser adversária

        if (piece.getType().equals("MAN")){return Math.abs(dRow) == 2;}
        if (piece.getType().equals("KING")){return true;}
        return false;
    }

    //move a peça, tira a capturada e dá 1 ponto; devolve true
    @Override public boolean apply(Board board, Movement move, Player player){
        PieceMovement m = (PieceMovement) move;
        Position captured = DiagonalPath.occupiedBetween(board, m.getFrom(), m.getTo()).get(0);

        Piece piece = board.getPiece(m.getFrom());
        board.removePiece(m.getFrom());
        board.removePiece(captured);
        board.setPiece(m.getTo(), piece);
        player.addPoints(1);
        return true;
    }
}