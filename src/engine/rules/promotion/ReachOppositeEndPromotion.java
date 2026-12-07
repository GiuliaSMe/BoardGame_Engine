package engine.rules.promotion;

import engine.board.Board;
import engine.core.Direction;
import engine.core.Piece;
import engine.core.Player;
import engine.core.Position;
import engine.movement.Movement;
import engine.movement.PieceMovement;

//MAN que parou na fileira final (a borda para onde o jogador olha) vira KING do mesmo dono
public class ReachOppositeEndPromotion implements PromotionRule{

    @Override public void apply(Board board, Movement move, Player player){
        if (!(move instanceof PieceMovement)){return;}
        Position to = ((PieceMovement) move).getTo();

        Piece piece = board.getPiece(to);
        if (piece == null || !piece.getType().equals("MAN")){return;}
        if (!reachedEnd(board, to, player.getDirection())){return;}

        String symbol = player.getPieceSymbol("KING"); //null = usa o símbolo do jogador
        board.setPiece(to, symbol != null ? new Piece(player, "KING", symbol) : new Piece(player, "KING"));
    }

    private boolean reachedEnd(Board board, Position to, Direction direction){
        if (direction == null){return false;}
        if (direction.getRowStep() > 0){return to.getRow() == board.getRows() - 1;}
        if (direction.getRowStep() < 0){return to.getRow() == 0;}
        if (direction.getColumnStep() > 0){return to.getColumn() == board.getColumns() - 1;}
        return to.getColumn() == 0;
    }
}