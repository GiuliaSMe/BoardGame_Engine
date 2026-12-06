package config;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction; //guarda um jeito de criar algo que precisa receber DOIS valores (linhas e colunas)

import engine.board.Board;
import engine.board.GridBoard;
import engine.board.WallsBoard;
import engine.core.GameManager;
import engine.core.Player;
import engine.exceptions.InvalidConfigurationException;
import engine.rules.end.EndCondition;
import engine.rules.move.MoveRule;
import engine.rules.turn.TurnRule;
import engine.rules.win.WinCondition;
import ui.UiManager;

//monta a partida a partir do GameConfig: tabuleiro, jogadores, regras e GameManager
//as regras quem cria é o RuleFactory; aqui só juntamos tudo
public class GameFactory{

    //nome do JSON -> jeito de criar o tabuleiro (recebe linhas e colunas)
    private static final Map<String, BiFunction<Integer, Integer, Board>> BOARD = new HashMap<>();

    static {
        BOARD.put("GRID", GridBoard::new);
        BOARD.put("WALLS", WallsBoard::new);
    }

    public static GameManager create(GameConfig config, UiManager ui) throws InvalidConfigurationException {
        Board board = createBoard(config.getBoard());
        Player[] players = createPlayers(config.getPlayers());

        MoveRule moveRule = RuleFactory.createMove(config.getRules().getMove());
        TurnRule turnRule = RuleFactory.createTurn(config.getRules().getTurn());
        WinCondition win = RuleFactory.createWin(config.getRules().getWinCondition());
        EndCondition end = RuleFactory.createEnd(config.getRules().getEndCondition(), win);

        return new GameManager(board, players, moveRule, turnRule, win, end, ui);
    }

    private static Board createBoard(GameConfig.BoardConfig cfg) throws InvalidConfigurationException {
        BiFunction<Integer, Integer, Board> receita = BOARD.get(cfg.getType());

        if (receita == null) {
            throw new InvalidConfigurationException("Tipo de tabuleiro '" + cfg.getType() + "' não reconhecido.");
        }
        return receita.apply(cfg.getRows(), cfg.getColumns());
    }

    //um jogador por símbolo; o id é a posição no array (começa em 0)
    private static Player[] createPlayers(GameConfig.PlayersConfig cfg) {
        String[] symbols = cfg.getSymbols();
        Player[] players = new Player[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
            players[i] = new Player(symbols[i], i);
        }
        return players;
    }
}