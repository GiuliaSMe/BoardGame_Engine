package ui.swing;

import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import engine.board.Board;
import engine.board.WallsBoard;
import engine.core.Player;
import engine.exceptions.InvalidMoveException;
import engine.movement.Movement;
import engine.rules.move.EmptyPositionMove;
import engine.rules.move.MoveRule;
import engine.rules.move.WallOnCellSideMove;
import ui.BackToMenuException;
import ui.UiManager;

//versão em janela da interface: faz o mesmo que o ConsoleUi, mas com menu, tabuleiro e cliques
//
//como funciona por dentro:
//a partida (GameManager) roda no Main e espera respostas, igual espera o teclado no terminal.
//a janela roda em outra linha de execução (a do Swing). quando o GameManager pede uma jogada,
//esta classe monta o formulário na janela e fica esperando numa "fila" até o jogador responder.
public class SwingUi implements UiManager {

    private JFrame frame;
    private GamePanel game;            //tela da partida atual (null = estamos no menu)
    private String gameTitle = "";     //nome do jogo escolhido, mostrado no painel
    private String menuNotice = null;  //erro para mostrar no menu (ex: JSON inválido)
    private String[] lastTitles = new String[0];

    //filas onde a janela "entrega" a resposta para quem está esperando
    private final BlockingQueue<Integer> menuAnswer = new LinkedBlockingQueue<>();
    private final BlockingQueue<List<String>> moveAnswer = new LinkedBlockingQueue<>();
    private final BlockingQueue<Boolean> endAnswer = new LinkedBlockingQueue<>();

    //"resposta" especial que a janela coloca na fila quando o jogador sai da partida
    //(comparada pela identidade: é sempre este mesmo objeto)
    private static final List<String> QUIT = new ArrayList<>();

    public SwingUi() {
        onWindow(() -> {
            frame = new JFrame("Board Game Engine");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(900, 620));
            frame.setSize(1120, 760);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new Backdrop());
            frame.setVisible(true);
        });
    }

    //----- menu -----

    @Override public int askGameChoice(String[] titles) {
        lastTitles = titles;
        String notice = menuNotice;
        onWindow(() -> {
            game = null;
            show(new MenuPanel(titles, notice, menuAnswer::add));
        });
        int choice = take(menuAnswer);
        menuNotice = null;
        if (choice > 0) {gameTitle = Theme.prettyTitle(titles[choice - 1]);}
        return choice;
    }

    //----- partida -----

    @Override public void showBoard(Board board, Player[] players) {
        //a "foto" é tirada aqui, antes de passar para a janela
        BoardSnapshot snap = BoardSnapshot.of(board);
        String[] symbols = new String[players.length];
        int[] points = new int[players.length];
        boolean anyPoints = false;
        for (int i = 0; i < players.length; i++) {
            symbols[i] = players[i].getSymbol();
            points[i] = players[i].getPoints();
            if (points[i] > 0) {anyPoints = true;}
        }
        boolean showPoints = anyPoints || board instanceof WallsBoard;

        onWindow(() -> {
            if (game == null) {
                game = new GamePanel(gameTitle, () -> moveAnswer.add(QUIT));
                show(game);
            }
            game.board.setSnapshot(snap);
            game.setPlayers(symbols, points, showPoints);
        });
    }

    @Override public Movement askMovement(Player player, MoveRule moveRule) throws InvalidMoveException {
        List<String> questions = new ArrayList<>(moveRule.requiredInputs());
        int id = player.getId();
        String symbol = player.getSymbol();
        //quando a jogada só "marca" uma casa (velha e liga dos pontos), mostra só a letra
        //quando a peça cai ou anda (connect four e damas), mostra a peça redonda
        boolean lettersOnly = moveRule instanceof EmptyPositionMove || moveRule instanceof WallOnCellSideMove;
        onWindow(() -> {
            game.setLettersOnly(lettersOnly);
            game.setTurn(id, symbol);
            game.askMove(questions, moveAnswer::add);
        });
        List<String> answers = take(moveAnswer);
        if (answers == QUIT) {
            game = null;
            throw new BackToMenuException(); //o Main pega e mostra o menu de novo
        }
        return moveRule.buildMovement(answers); //quem entende as respostas é a regra, não a tela
    }

    @Override public void showError(String errorText) {
        String text = errorText == null ? "" : errorText.trim();
        if (game != null) {
            onWindow(() -> game.setStatus(text));
        } else {
            //fora da partida (ex: JSON inválido): o erro aparece no menu
            menuNotice = text;
            String[] titles = lastTitles;
            onWindow(() -> show(new MenuPanel(titles, text, menuAnswer::add)));
        }
    }

    @Override public void showDraw() {
        showEndAndWait("Empate!");
    }

    @Override public void showWinner(Player player) {
        String text = "Jogador " + (player.getId() + 1) + " (" + player.getSymbol() + ") venceu!";
        if (player.getPoints() > 0) {text += "  " + player.getPoints() + " pts";}
        showEndAndWait(text);
    }

    //mostra o resultado e espera o jogador clicar em "Voltar ao menu"
    private void showEndAndWait(String result) {
        onWindow(() -> game.showEnd(result, () -> endAnswer.add(true)));
        take(endAnswer);
        game = null;
    }

    @Override public void close() {
        onWindow(() -> frame.dispose());
        System.exit(0);
    }

    //----- ajudantes -----

    //troca a tela que aparece dentro da janela
    private void show(JComponent screen) {
        frame.setContentPane(screen);
        frame.revalidate();
        frame.repaint();
    }

    //roda o código na linha de execução da janela e espera terminar
    private static void onWindow(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {action.run(); return;}
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (Exception e) {
            throw new RuntimeException("Falha ao atualizar a janela: " + e.getMessage(), e);
        }
    }

    //espera até a janela colocar uma resposta na fila
    private static <T> T take(BlockingQueue<T> queue) {
        try {
            return queue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("A espera pela resposta foi interrompida.");
        }
    }
}
