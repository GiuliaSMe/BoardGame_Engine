package engine.rules.move;

import java.util.List;

import engine.board.Board;
import engine.core.*;
import engine.exceptions.InvalidMoveException;
import engine.movement.Movement;
import engine.movement.PieceMovement;

//Damas: movimento simples na diagonal
//MAN anda 1 casa para frente; KING anda qualquer distância, sem pular peças
//captura ainda não existe aqui, por isso apply devolve false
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
        PieceMovement m = (PieceMovement) move;
        Position from = m.getFrom();
        Position to = m.getTo();

        if (!board.cellExists(from) || !board.cellExists(to)){return false;}

        Piece piece = board.getPiece(from);
        if (piece == null || piece.getPlayer() != player){return false;} //tem que ser peça do jogador da vez
        if (board.isCellOcupied(to)){return false;}

        int dRow = to.getRow() - from.getRow();
        int dColumn = to.getColumn() - from.getColumn();
        if (dRow == 0 || Math.abs(dRow) != Math.abs(dColumn)){return false;} //tem que ser diagonal

        if (piece.getType().equals("MAN")){
            return Math.abs(dRow) == 1 && isForward(player, dRow, dColumn);
        }
        if (piece.getType().equals("KING")){
            return isPathClear(board, from, dRow, dColumn);
        }
        return false;
    }

    //não pontua (captura entra depois)
    @Override public boolean apply(Board board, Movement move, Player player){
        PieceMovement m = (PieceMovement) move;
        Piece piece = board.getPiece(m.getFrom());
        board.removePiece(m.getFrom());
        board.setPiece(m.getTo(), piece); //Piece é imutável, então a mesma peça vai para a nova casa
        return false;
    }

    //para frente = no sentido para onde o jogador olha
    private boolean isForward(Player player, int dRow, int dColumn){
        Direction direction = player.getDirection();
        if (direction == null){
            throw new IllegalStateException("DIAGONAL exige 'directions' em players.");
        }
        return dRow * direction.getRowStep() + dColumn * direction.getColumnStep() > 0;
    }

    //todas as casas entre a origem e o destino precisam estar vazias (o destino já foi conferido)
    private boolean isPathClear(Board board, Position from, int dRow, int dColumn){
        int stepRow = Integer.signum(dRow);
        int stepColumn = Integer.signum(dColumn);
        for (int i = 1; i < Math.abs(dRow); i++){
            Position p = new Position(from.getRow() + i * stepRow, from.getColumn() + i * stepColumn);
            if (board.isCellOcupied(p)){return false;}
        }
        return true;
    }

    private int toInt(String text, String field) throws InvalidMoveException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidMoveException(field + " deve ser um número.");
        }
    }
}