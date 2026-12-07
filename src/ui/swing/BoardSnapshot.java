package ui.swing;

import engine.board.Board;
import engine.board.WallsBoard;
import engine.core.Piece;
import engine.core.Position;

//"foto" do tabuleiro num momento
//a partida roda numa linha de execução e a janela desenha em outra;
//a janela desenha a partir desta cópia para nunca ler o tabuleiro no meio de uma jogada
final class BoardSnapshot {
    final int rows;
    final int columns;
    final boolean hasWalls;          //true = tabuleiro de paredes (Liga dos Pontos)
    final String[][] symbols;        //símbolo da peça em cada casa (null = vazia)
    final int[][] owners;            //id do dono da peça em cada casa
    final boolean[][] kings;         //true = a peça é dama
    final boolean[][][] walls;       //paredes de cada casa: [linha][coluna][0=cima, 1=baixo, 2=esquerda, 3=direita]

    static final char[] SIDES = {'u', 'd', 'l', 'r'};

    private BoardSnapshot(int rows, int columns, boolean hasWalls) {
        this.rows = rows;
        this.columns = columns;
        this.hasWalls = hasWalls;
        this.symbols = new String[rows][columns];
        this.owners = new int[rows][columns];
        this.kings = new boolean[rows][columns];
        this.walls = new boolean[rows][columns][4];
    }

    static BoardSnapshot of(Board board) {
        boolean hasWalls = board instanceof WallsBoard;
        BoardSnapshot snap = new BoardSnapshot(board.getRows(), board.getColumns(), hasWalls);

        for (int r = 0; r < snap.rows; r++) {
            for (int c = 0; c < snap.columns; c++) {
                Position pos = new Position(r, c);
                Piece piece = board.getPiece(pos);
                if (piece != null) {
                    snap.symbols[r][c] = piece.getSymbol();
                    snap.owners[r][c] = piece.getPlayer().getId();
                    snap.kings[r][c] = "KING".equals(piece.getType());
                }
                if (hasWalls) {
                    for (int s = 0; s < 4; s++) {
                        snap.walls[r][c][s] = ((WallsBoard) board).isWallOcupied(pos, SIDES[s]);
                    }
                }
            }
        }
        return snap;
    }
}
