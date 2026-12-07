package engine.rules.capture;

import engine.board.Board;
import engine.core.Player;
import engine.movement.Movement;

//contrato de captura: pular e tirar uma peça do adversário
//não monta a jogada (isso é da MoveRule), só confere e executa
public interface CaptureRule{

    //true se essa jogada é uma captura permitida no estado atual do tabuleiro
    boolean isValid(Board board, Movement move, Player player);

    //executa a captura (move a peça, tira a capturada, dá o ponto)
    //devolve true se capturou (a TurnRule usa isso, igual ao MoveRule.apply)
    boolean apply(Board board, Movement move, Player player);
}