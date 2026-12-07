package engine.rules.paths;

import java.util.ArrayList;
import java.util.List;

import engine.board.Board;
import engine.core.Position;

//utilitário: devolve as casas ocupadas no caminho entre dois pontos de uma diagonal
//não conta a origem nem o destino
//só mede: quem decide se a jogada vale é a regra que usa (andar ou capturar)
//espera uma diagonal de verdade: quem chama confere isso antes
public class DiagonalPath{

    public static List<Position> occupiedBetween(Board board, Position from, Position to){
        int distance = Math.abs(to.getRow() - from.getRow());
        int stepRow = Integer.signum(to.getRow() - from.getRow());
        int stepColumn = Integer.signum(to.getColumn() - from.getColumn());

        List<Position> found = new ArrayList<>();
        for (int i = 1; i < distance; i++){
            Position p = new Position(from.getRow() + i * stepRow, from.getColumn() + i * stepColumn);
            if (board.isCellOcupied(p)){found.add(p);}
        }
        return found;
    }
}