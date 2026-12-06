package engine.rules.win;

import engine.board.Board;
import engine.core.Piece;
import engine.core.Player;
import engine.core.Position;

public class AlignmentWin implements WinCondition{

    private int quantity;

    public AlignmentWin(int quantity){
        this.quantity = quantity;
    }

    @Override
    public Player getWinner(Board board, Player[] players){
        // as 4 direções: {quanto anda na linha, quanto anda na coluna}
        int[][] direcoes = { {0, 1}, {1, 0}, {1, 1}, {1, -1} };

        // passa por cada casa do tabuleiro
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getColumns(); c++) {
                Piece peca = board.getPiece(new Position(r, c));
                if (peca == null) {
                    continue; // casa vazia: pula para a próxima
                }

                // testa cada direção a partir dessa casa
                for (int[] d : direcoes) {
                    if (contaSeguidas(board, r, c, d[0], d[1], peca.getPlayer()) >= quantity) {
                        return peca.getPlayer(); // achou: esse jogador venceu
                    }
                }
            }
        }
        return null; // ninguém fez linha
    }
    // conta quantas peças do mesmo dono aparecem seguidas, andando numa direção
    private int contaSeguidas(Board board, int r, int c, int passoLinha, int passoColuna, Player dono) {
        int total = 0;
        Position pos = new Position(r, c);

        // continua andando enquanto a casa existir e a peça for do mesmo dono
        while (board.cellExists(pos)
                && board.getPiece(pos) != null
                && board.getPiece(pos).getPlayer() == dono) {
            total++;
            r += passoLinha;
            c += passoColuna;
            pos = new Position(r, c);
        }
        return total;
    } 
}