package ui;

import engine.board.Board;
import engine.core.Player;
import engine.exceptions.InvalidMoveException;
import engine.movement.Movement;
import engine.rules.move.MoveRule;

//contrato da tela: tudo o que a engine precisa pedir ou mostrar ao jogador
//o GameManager só conhece este contrato, então não sabe se a tela é o terminal (ConsoleUi) ou a janela (SwingUi)
public interface UiManager {

    //desenha o tabuleiro e o placar
    void showBoard(Board board, Player[] players);

    //faz as perguntas que a regra pedir e devolve a jogada montada pela regra
    Movement askMovement(Player player, MoveRule moveRule) throws InvalidMoveException;

    //mostra uma mensagem de erro (jogada inválida, JSON com problema...)
    void showError(String errorText);

    //fim de jogo sem vencedor
    void showDraw();

    //fim de jogo com vencedor
    void showWinner(Player player);

    //mostra o menu de jogos e devolve o número escolhido (0 = sair)
    int askGameChoice(String[] titles);

    //fecha a tela quando o programa termina (no terminal não precisa fazer nada)
    default void close() {}
}
