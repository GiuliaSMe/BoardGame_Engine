package engine.rules.move;

import java.util.List;

import engine.board.Board;
import engine.core.Piece;
import engine.core.Player;
import engine.core.Position;
import engine.exceptions.InvalidMoveException;
import engine.movement.CellMovement;
import engine.movement.Movement;

//jogo da velha -> coloca a peça do jogador em uma celular vazia
public class EmptyPositionMove implements MoveRule{

    @Override public List<String> requiredInputs(){
        return List.of("Linha", "Coluna");
    }

    //só converte texto em número; quem confere se a casa existe é o isValid
    @Override public Movement buildMovement(List<String> answers) throws InvalidMoveException {
        int row = toInt(answers.get(0), "Linha");
        int column = toInt(answers.get(1), "Coluna");
        return new CellMovement(new Position(row, column));
    }

    //não pontua, por isso devolve false
    @Override public boolean isValid(Board board, Movement move, Player player){
        if (!(move instanceof CellMovement)){
            return false;
        }
        Position target = ((CellMovement) move).getTarget();
        if(board.cellExists(target) && !board.isCellOcupied(target)){
        return true;
        }
        return false;
    }

    @Override public boolean apply(Board board, Movement move, Player player){
        //decobre onde o jogador quer jogar
        Position target = ((CellMovement) move).getTarget();
        //faz a jogada
        board.setPiece(target, new Piece(player, "DEFAULT"));
        return false;
    }

    private int toInt(String text, String field) throws InvalidMoveException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidMoveException(field + " deve ser um número.");
        }
    }

}