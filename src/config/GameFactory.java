package config;

import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction; //guarda um jeito de criar algo que precisa receber DOIS valores (linhas e colunas)

import engine.board.*;
import engine.core.*;
import engine.exceptions.InvalidConfigurationException;
import engine.rules.end.EndCondition;
import engine.rules.move.MoveRule;
import engine.rules.turn.TurnRule;
import engine.rules.win.WinCondition;
import engine.rules.capture.CaptureRule;
import engine.rules.promotion.PromotionRule;
import ui.UiManager;

//monta a partida a partir do GameConfig: tabuleiro, jogadores, regras e GameManager
//as regras quem cria é o RuleFactory; aqui só juntamos tudo
public class GameFactory{

    //nome do JSON -> jeito de criar o tabuleiro (recebe linhas e colunas)
    private static final Map<String, BiFunction<Integer, Integer, Board>> BOARD = new HashMap<>();

    //tipos de peça aceitos no JSON (só nomes, sem comportamento)
    private static final Set<String> PIECE_TYPES = Set.of("DEFAULT", "MAN", "KING");

    static {
        BOARD.put("GRID", GridBoard::new);
        BOARD.put("WALLS", WallsBoard::new);
    }

    public static GameManager create(GameConfig config, UiManager ui) throws InvalidConfigurationException {
        Board board = createBoard(config.getBoard());
        Player[] players = createPlayers(config.getPlayers());
        placeInitialPieces(config.getPieces(), board, players);        

        MoveRule moveRule = RuleFactory.createMove(config.getRules().getMove());
        TurnRule turnRule = RuleFactory.createTurn(config.getRules().getTurn());
        WinCondition win = RuleFactory.createWin(config.getRules().getWinCondition());
        EndCondition end = RuleFactory.createEnd(config.getRules().getEndCondition(), win);

        //captura e promoção são opcionais: sem o campo no JSON, a regra fica null
        String captureName = config.getRules().getCapture();
        String promotionName = config.getRules().getPromotion();
        CaptureRule capture = captureName == null ? null : RuleFactory.createCapture(captureName);
        PromotionRule promotion = promotionName == null ? null : RuleFactory.createPromotion(promotionName);

        return new GameManager(board, players, moveRule, turnRule, win, end, capture, promotion, ui);
    }

    private static Board createBoard(GameConfig.BoardConfig cfg) throws InvalidConfigurationException{
        BiFunction<Integer, Integer, Board> receita = BOARD.get(cfg.getType());

        if (receita == null) {
            throw new InvalidConfigurationException("Tipo de tabuleiro '" + cfg.getType() + "' não reconhecido.");
        }
        return receita.apply(cfg.getRows(), cfg.getColumns());
    }

    //um jogador por símbolo; o id é a posição no array (começa em 0)
    //directions é opcional, mas se vier precisa ter um item por jogador
    private static Player[] createPlayers(GameConfig.PlayersConfig cfg) throws InvalidConfigurationException {
        String[] symbols = cfg.getSymbols();
        String[] directions = cfg.getDirections();

        if (directions != null && directions.length != symbols.length) {
            throw new InvalidConfigurationException("'directions' tem " + directions.length + " itens, mas o jogo tem " + symbols.length + " jogadores.");
        }

        Player[] players = new Player[symbols.length];
        for (int i = 0; i < symbols.length; i++) {
            Direction direction = directions == null ? null : Direction.fromText(directions[i]);
            players[i] = new Player(symbols[i], i, direction);
        }
        return players;
    }

    //coloca as peças iniciais; pieces null = jogo sem peças iniciais (Velha, Liga dos Pontos, Connect Four)
    private static void placeInitialPieces(GameConfig.PieceConfig[] pieces, Board board, Player[] players) throws InvalidConfigurationException{
        if (pieces == null) {return;}

        for (GameConfig.PieceConfig cfg : pieces) {
            if (!PIECE_TYPES.contains(cfg.getType())) {
                throw new InvalidConfigurationException("Tipo de peça '" + cfg.getType() + "' não reconhecido.");
            }

            //no JSON o jogador conta a partir de 1; no array, a partir de 0
            int playerNumber = cfg.getPlayer();
            if (playerNumber < 1 || playerNumber > players.length) {
                throw new InvalidConfigurationException("Peça com jogador " + playerNumber + ", mas o jogo tem " + players.length + " jogadores.");
            }
            Player owner = players[playerNumber - 1];
            //anota o símbolo próprio do tipo (ex: dama), mesmo que não haja peças iniciais dele
            if (cfg.getSymbol() != null) {
                owner.setPieceSymbol(cfg.getType(), cfg.getSymbol());
            }

            if (cfg.getInitialPositions() == null) {
                throw new InvalidConfigurationException("A peça do tipo '" + cfg.getType()
                        + "' não tem 'initialPositions'.");
            }

            for (int[] xy : cfg.getInitialPositions()) {
                if (xy == null || xy.length != 2) {
                    throw new InvalidConfigurationException("Posição inicial inválida: cada posição deve ser [linha, coluna].");
                }
                Position position = new Position(xy[0], xy[1]);

                if (!board.cellExists(position)) {
                    throw new InvalidConfigurationException("Posição inicial " + position + " não existe no tabuleiro.");
                }
                if (board.isCellOcupied(position)) {
                    throw new InvalidConfigurationException("Posição inicial " + position + " já está ocupada.");
                }

                Piece piece = cfg.getSymbol() != null
                        ? new Piece(owner, cfg.getType(), cfg.getSymbol())
                        : new Piece(owner, cfg.getType());
                board.setPiece(position, piece);
            }
        }
    }
}