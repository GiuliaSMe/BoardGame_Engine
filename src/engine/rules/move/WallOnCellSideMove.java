package engine.rules.move;

import java.util.List;

import engine.board.Board;
import engine.board.WallsBoard;
import engine.core.Piece;
import engine.core.Player;
import engine.core.Position;
import engine.exceptions.InvalidMoveException;
import engine.movement.Movement;
import engine.movement.WallMovement;

//Liga dos Pontos: coloca uma parede num lado da célula; fechar caixinha dá ponto
public class WallOnCellSideMove implements MoveRule {

    @Override public List<String> requiredInputs(){
        return List.of("Linha", "Coluna", "Lado (u=cima, d=baixo, l=esquerda, r=direita)");
    }

    @Override public Movement buildMovement(List<String> answers) throws InvalidMoveException {
        int row = toInt(answers.get(0), "Linha");
        int column = toInt(answers.get(1), "Coluna");
        String sideText = answers.get(2).toLowerCase();
        char side = sideText.isEmpty() ? ' ' : sideText.charAt(0); //vazio vira ' ', que o isValid recusa
        return new WallMovement(new Position(row, column), side);
    }

    @Override public boolean isValid(Board board, Movement move, Player player){
        WallsBoard walls = asWallsBoard(board);
        WallMovement wall = (WallMovement) move;
        char side = wall.getSide();

        if (side != 'u' && side != 'd' && side != 'l' && side != 'r'){return false;}
        if (!walls.cellExists(wall.getCell())){return false;}
        return !walls.isWallOcupied(wall.getCell(), side);
    }

    //devolve true se fechou pelo menos uma caixinha (a TurnRule usa isso)
    @Override public boolean apply(Board board, Movement move, Player player){
        WallsBoard walls = asWallsBoard(board);
        WallMovement wall = (WallMovement) move;

        List<Position> closed = walls.setWall(wall.getCell(), wall.getSide());
        for (Position cell : closed){
            walls.setPiece(cell, new Piece(player, "DEFAULT"));
            player.addPoints(1);
        }
        return !closed.isEmpty();
    }

    //segunda checagem: o GameLoader já confere a combinação, mas se escapar, a mensagem é clara
    private WallsBoard asWallsBoard(Board board){
        if (!(board instanceof WallsBoard)){
            throw new IllegalStateException("WALL_ON_CELL_SIDE exige um tabuleiro do tipo WALLS.");
        }
        return (WallsBoard) board;
    }

    private int toInt(String text, String field) throws InvalidMoveException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidMoveException(field + " deve ser um número.");
        }
    }
}