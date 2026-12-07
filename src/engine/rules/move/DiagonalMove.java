package engine.rules.move;

import java.util.List;

import engine.board.Board;
import engine.core.*;
import engine.exceptions.InvalidMoveException;
import engine.movement.Movement;
import engine.movement.PieceMovement;
import engine.rules.paths.DiagonalPath;

//Damas: movimento diagonal simples (sem captura e sem promoção, que são regras separadas)
//MAN anda 1 casa para frente; KING anda qualquer distância com o caminho livre
public class DiagonalMove implements MoveRule{

    @Override public List<String> requiredInputs(){
        return List.of("Linha de origem", "Coluna de origem", "Linha de destino", "Coluna de destino");
    }

    //só converte texto em número; quem confere o resto é o isValid
    @Override public Movement buildMovement(List<String> answers) throws InvalidMoveException {
        Position from = new Position(toInt(answers.get(0), "Linha de origem"), toInt(answers.get(1), "Coluna de origem"));
        Position to = new Position(toInt(answers.get(2), "Linha de destino"), toInt(answers.get(3), "Coluna de destino"));
        return new PieceMovement(from, to);
    }

    @Override public boolean isValid(Board board, Movement move, Player player){
        if (!(move instanceof PieceMovement)){return false;}
        Position from = ((PieceMovement) move).getFrom();
        Position to = ((PieceMovement) move).getTo();

        if (!board.cellExists(from) || !board.cellExists(to)){return false;}

        Piece piece = board.getPiece(from);
        if (piece == null || piece.getPlayer() != player){return false;}
        if (board.isCellOcupied(to)){return false;}

        int toRow = to.getRow() - from.getRow();
        int toColumn = to.getColumn() - from.getColumn();
        if (toRow == 0 || Math.abs(toRow) != Math.abs(toColumn)){return false;}

        if (piece.getType().equals("MAN")){
            return Math.abs(toRow) == 1 && isForward(player, toRow, toColumn);
        }
        if (piece.getType().equals("KING")){
            return DiagonalPath.occupiedBetween(board, from, to).isEmpty(); //caminho livre
        }
        return false;
    }

    //só move a peça; não pontua, por isso devolve false
    @Override public boolean apply(Board board, Movement move, Player player){
        PieceMovement m = (PieceMovement) move;
        Piece piece = board.getPiece(m.getFrom());
        board.removePiece(m.getFrom());
        board.setPiece(m.getTo(), piece);
        return false;
    }

    //para frente = no sentido para onde o jogador olha
    private boolean isForward(Player player, int toRow, int toColumn){
        Direction direction = player.getDirection();
        if (direction == null){
            throw new IllegalStateException("DIAGONAL exige 'directions' em players.");
        }
        return toRow * direction.getRowStep() + toColumn * direction.getColumnStep() > 0;
    }

    private int toInt(String text, String field) throws InvalidMoveException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidMoveException(field + " deve ser um número.");
        }
    }
}