package engine.rules.move;

import engine.board.Board;
import engine.core.Piece;
import engine.core.Player;
import engine.core.Position;
import engine.movement.CellMovement;
import engine.movement.Movement;

//jogo da velha -> coloca a peça do jogador em uma celular vazia
public class EmptyPositionMove implements MoveRule{

    @Override
    public boolean isValid(Board board, Movement move){
        if (!(move instanceof CellMovement)){
            return false;
        }
        Position target = ((CellMovement) move).getTarget();
        if(board.cellExists(target) && !board.isCellOcupied(target)){
        return true;
        }
        return false;
    }

    @Override
    public boolean apply(Board board, Movement move, Player player){
        //decobre onde o jogador quer jogar
        Position target = ((CellMovement) move).getTarget();
        //faz a jogada
        board.setPiece(target, new Piece(player, "DEFAULT"));
        return false;
    }

}