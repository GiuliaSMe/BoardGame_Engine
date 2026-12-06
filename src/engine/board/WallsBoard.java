package engine.board;

import engine.core.*;
import java.util.ArrayList;
import java.util.List;

public class WallsBoard extends Board{
    private int[][] matrixWalls; 

    //valores binários simbolizam cada posiçao de parede (0b inicial indica pro java que é binario) (escolha arbitraria)
    private static int up = 0b1000;
    private static int down = 0b0100;
    private static int left = 0b0010;
    private static int right = 0b0001;

    public WallsBoard(int rows, int columns){
        super(rows,columns);
        this.matrixWalls = new int[rows][columns]; 
    }

    //coloca a parede (e a mesma parede vista pela vizinha) e devolve as células que fecharam
    //a regra de jogada é quem dá o ponto; o tabuleiro só informa o fato
    public List<Position> setWall(Position cell, char side){
        int row = cell.getRow();
        int column = cell.getColumn();

        int wall;
        int neighborWall;
        int neighborRow = row;
        int neighborColumn = column;

        switch (side) {
            case 'u': wall = up;    neighborWall = down;  neighborRow = row - 1;       break;
            case 'd': wall = down;  neighborWall = up;    neighborRow = row + 1;       break;
            case 'l': wall = left;  neighborWall = right; neighborColumn = column - 1; break;
            case 'r': wall = right; neighborWall = left;  neighborColumn = column + 1; break;
            default: return new ArrayList<>();
        }

        List<Position> closed = new ArrayList<>();

        this.matrixWalls[row][column] = this.matrixWalls[row][column] | wall;
        if (isCellClosed(cell)){closed.add(cell);}

        Position neighbor = new Position(neighborRow, neighborColumn);
        if (cellExists(neighbor)){
            this.matrixWalls[neighborRow][neighborColumn] = this.matrixWalls[neighborRow][neighborColumn] | neighborWall;
            if (isCellClosed(neighbor)){closed.add(neighbor);}
        }
        return closed;
    }

    //célula fechada = as 4 paredes colocadas
    private boolean isCellClosed(Position position){
        return this.matrixWalls[position.getRow()][position.getColumn()] == 0b1111;
    }

    //verifica se a parede está ocupada
    public boolean isWallOcupied(int row, int column, char side){
        switch (side) {
            case 'u':
                if ((this.matrixWalls[row][column] & up) != 0){return true;}
                else {return false;}
            case 'd':
                if ((this.matrixWalls[row][column] & down) != 0){return true;}
                else {return false;}
            case 'l':
                if ((this.matrixWalls[row][column] & left) != 0){return true;}
                else {return false;}
            case 'r':
                if ((this.matrixWalls[row][column] & right) != 0){return true;}
                else {return false;}
            default:
                return false;
        }
    }

    public boolean isWallOcupied(Position position, char side){
        return isWallOcupied(position.getRow(), position.getColumn(), side);
    }

    @Override public String getBoard(){
        StringBuilder board = new StringBuilder();

        board.append("   "); // espaço da coluna dos números das linhas
        for (int c = 0; c < columns; c++) {
            board.append(String.format("  %-2d", c));
        }
        board.append("\n");

        for (int l = 0; l < rows; l++) {
            // linha dos pontos + paredes horizontais
            board.append("   ");
            for (int c = 0; c < columns; c++) {
                board.append("+");
                board.append(isWallOcupied(l, c, 'u') ? "---" : "   ");
            }
            board.append("+\n");

            // linha das células: parede esquerda + conteúdo
            board.append(String.format("%2d ", l));
            for (int c = 0; c < columns; c++) {
                board.append(isWallOcupied(l, c, 'l') ? "|" : " ");
                Piece piece = matrixOcupied[l][c];
                String symbol = piece != null ? piece.getSymbol() : null;
                board.append(symbol != null ? " " + symbol + " " : "   ");
            }
            board.append(isWallOcupied(l, columns - 1, 'r') ? "|" : " ");
            board.append("\n");
        }

        // última linha de pontos
        board.append("   ");
        for (int c = 0; c < columns; c++) {
            board.append("+");
            board.append(isWallOcupied(rows - 1, c, 'd') ? "---" : "   ");
        }
        board.append("+\n");

        return board.toString();
    }
}