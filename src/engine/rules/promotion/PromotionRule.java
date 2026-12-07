package engine.rules.promotion;

import engine.board.Board;
import engine.core.Player;
import engine.movement.Movement;

//contrato de promoção: troca uma peça por outra quando ela cumpre uma condição
//roda depois que a jogada (andar ou capturar) já foi aplicada
public interface PromotionRule{

    //olha onde a peça parou e, se for o caso, troca por outra
    //não devolve nada: se não promoveu, simplesmente não faz nada
    void apply(Board board, Movement move, Player player);
}