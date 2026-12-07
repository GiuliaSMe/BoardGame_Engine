package engine.rules.move;

import engine.board.Board;
import engine.movement.Movement;
import engine.core.Player;
import java.util.List;
import engine.exceptions.InvalidMoveException;

//contrato de jogada
//Liga dos Pontos: coloca uma parede num lado da célula
//Jogo da Velha: coloca a peça do jogador numa célula vazia
public interface MoveRule {

    //true se a jogada pode ser feita no estado atual do tabuleiro
    boolean isValid(Board board, Movement move, Player player);

    //aplica a jogada no tabuleiro
    //devolve true se o jogador pontuou (usado pela TurnRule para decidir quem joga depois)
    boolean apply(Board board, Movement move, Player player);

    //as perguntas que a tela deve fazer ao jogador, na ordem. ex: ["Linha", "Coluna"]
    List<String> requiredInputs();

    //monta o Movement a partir das respostas (na mesma ordem das perguntas)
    //lança InvalidMoveException se alguma resposta não fizer sentido (ex: "abc" na linha)
    Movement buildMovement(List<String> answers) throws InvalidMoveException;
}
