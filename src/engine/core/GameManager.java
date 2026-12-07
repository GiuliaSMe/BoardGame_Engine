package engine.core;

import engine.board.Board;
import engine.movement.Movement;
import engine.rules.end.EndCondition;
import engine.rules.move.MoveRule;
import engine.rules.turn.TurnRule;
import engine.rules.win.WinCondition;
import engine.rules.capture.CaptureRule;
import engine.rules.promotion.PromotionRule;
import engine.exceptions.InvalidMoveException;
import ui.UiManager;

//conduz a partida: não conhece nenhum jogo, só segue o roteiro chamando as regras
/*Fluxo de trabalhoi:
- Depois de aplicar a jogada, o GameManager pergunta ao EndCondition se acabou.
- Se acabou, pergunta ao WinCondition quem ganhou e chama state.finish(winner). Vencedor null significa empate.
- Se não acabou, chama o TurnRule com o valor que o apply devolveu (pontuou ou não).
*/
public class GameManager{
    private Board board;
    private Player[] players;
    private MoveRule moveRule;
    private TurnRule turnRule;
    private CaptureRule captureRule;       //null = jogo sem captura
    private PromotionRule promotionRule;   //null = jogo sem promoção
    private WinCondition winCondition;
    private EndCondition endCondition;
    private UiManager ui;
    private GameState state; //nasce zerado, por isso o próprio GameManager cria

    public GameManager(Board board, Player[] players, MoveRule moveRule, TurnRule turnRule, WinCondition winCondition, EndCondition endCondition, CaptureRule captureRule, PromotionRule promotionRule, UiManager ui) {
        this.board = board;
        this.players = players;
        this.moveRule = moveRule;
        this.turnRule = turnRule;
        this.winCondition = winCondition;
        this.endCondition = endCondition;
        this.captureRule = captureRule;
        this.promotionRule = promotionRule;
        this.ui = ui;
        this.state = new GameState();
    }

    //game loop
    public void play() {
        while (!state.isFinished()) {
            ui.showBoard(board, players);

            Player player = players[state.getCurrentPlayerIndex()];
            Movement move = askValidMove(player);

            //apply devolve se o jogador pontuou (a TurnRule usa isso)
            boolean scored = applyMove(move, player);
            if (promotionRule != null) {promotionRule.apply(board, move, player);}

            if (endCondition.isGameOver(board, players)) {
                state.finish(winCondition.getWinner(board, players)); //null = empate
            } else {
                int next = turnRule.nextPlayer(state.getCurrentPlayerIndex(), players.length, scored);
                state.setCurrentPlayerIndex(next);
            }
        }
        ui.showBoard(board, players);
        showResult();
    }

    //pede a jogada e repete até a regra aceitar
    //resposta mal formada (buildMovement) ou jogada que não vale (isValid) caem no mesmo "tente de novo"
    private Movement askValidMove(Player player) {
        while (true) {
            try {
                Movement move = ui.askMovement(player, moveRule);
                if (isAccepted(move, player)) {return move;}
                ui.showError("\nJogada inválida, tente de novo.");
            } catch (InvalidMoveException e) {
                ui.showError("\n" + e.getMessage());
            }
        }
    }

    //a jogada vale se a regra de movimento OU a de captura aceitar
    private boolean isAccepted(Movement move, Player player) {
        if (moveRule.isValid(board, move, player)) {return true;}
        return captureRule != null && captureRule.isValid(board, move, player);
    }

    //aplica a regra que aceitou; devolve se pontuou (a TurnRule usa isso)
    private boolean applyMove(Movement move, Player player) {
        if (moveRule.isValid(board, move, player)) {return moveRule.apply(board, move, player);}
        return captureRule.apply(board, move, player);
    }

    private void showResult() {
        if (state.getWinner() == null) {ui.showDraw();}
        else {ui.showWinner(state.getWinner());}
    }
    
}