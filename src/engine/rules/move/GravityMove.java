package engine.rules.move;

import java.util.List;

import engine.board.Board;
import engine.core.Piece;
import engine.core.Player;
import engine.core.Position;
import engine.exceptions.InvalidMoveException;
import engine.movement.ColumnMovement;
import engine.movement.Movement;

//Connect Four: o jogador escolhe a coluna e a peça cai até a última casa livre
//o "chão" é a última linha do tabuleiro (a linha 0 é o topo, como no desenho)
public class GravityMove implements MoveRule {

    @Override public List<String> requiredInputs(){
        return List.of("Coluna");
    }

    //só converte texto em número; quem confere se a coluna existe e tem espaço é o isValid
    @Override public Movement buildMovement(List<String> answers) throws InvalidMoveException {
        try {
            return new ColumnMovement(Integer.parseInt(answers.get(0)));
        } catch (NumberFormatException e) {
            throw new InvalidMoveException("Coluna deve ser um número.");
        }
    }

    //válida se a coluna existe e ainda tem pelo menos uma casa vazia
    @Override public boolean isValid(Board board, Movement move, Player player){
        if (!(move instanceof ColumnMovement)){return false;}
        int column = ((ColumnMovement) move).getColumn();
        return findRow(board, column) != -1;
    }

    //não pontua, por isso devolve false
    @Override public boolean apply(Board board, Movement move, Player player){
        int column = ((ColumnMovement) move).getColumn();
        int row = findRow(board, column);
        board.setPiece(new Position(row, column), new Piece(player, "DEFAULT"));
        return false;
    }

    //linha onde a peça pára: a de maior número que esteja vazia na coluna
    //devolve -1 se a coluna não existe ou está cheia
    private int findRow(Board board, int column){
        if (column < 0 || column >= board.getColumns()){return -1;}
        for (int row = board.getRows() - 1; row >= 0; row--){
            if (!board.isCellOcupied(new Position(row, column))){return row;}
        }
        return -1;
    }
}