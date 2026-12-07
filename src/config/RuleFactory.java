package config;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;  // guarda um jeito de criar algo
import java.util.function.Function;  // guarda um jeito de criar algo, mas precisa receber uma informação antes

import config.GameConfig.WinConfig;
import engine.exceptions.InvalidConfigurationException;
import engine.rules.turn.*;
import engine.rules.move.*;   
import engine.rules.win.*;   
import engine.rules.end.*;  
import engine.rules.capture.*;
import engine.rules.promotion.*; 

// O JSON só tem textos, tipo "ALTERNATE".
// Esta classe lê esse texto e cria a regra de verdade, tipo new AlternateTurn().
public class RuleFactory {

    // Lista das regras de TURNO.
    // Cada nome do JSON fica ligado ao jeito de criar a regra.
    private static final Map<String, Supplier<TurnRule>> TURN = new HashMap<>();

    // Lista das regras de JOGADA.
    // Cada nome do JSON fica ligado ao jeito de criar a regra.
    private static final Map<String, Supplier<MoveRule>> MOVE = new HashMap<>();

    // Lista das regras de VITÓRIA.
    // Para criar, precisa receber o pedaço "winCondition" do JSON
    // (porque algumas regras precisam do número "quantity", ex: 3 em linha).
    private static final Map<String, Function<WinConfig, WinCondition>> WIN = new HashMap<>();

    // Lista das regras de FIM DE JOGO.
    // Para criar, precisa receber a regra de vitória
    // (porque "fim quando alguém ganha" precisa saber como se ganha).
    private static final Map<String, Function<WinCondition, EndCondition>> END = new HashMap<>();

    // Lista das regras de CAPTURA e de PROMOÇÃO (opcionais no JSON)
    private static final Map<String, Supplier<CaptureRule>> CAPTURE = new HashMap<>();
    private static final Map<String, Supplier<PromotionRule>> PROMOTION = new HashMap<>();

    // preenche as três listas
    static {
        // turno: nome do JSON -> classe que vai ser criada
        TURN.put("ALTERNATE", AlternateTurn::new);
        TURN.put("EXTRA_TURN_ON_SCORE", ExtraTurnOnScore::new);

        // jogada: nome do JSON -> classe que vai ser criada
        MOVE.put("EMPTY_POSITION", EmptyPositionMove::new);
        MOVE.put("WALL_ON_CELL_SIDE", WallOnCellSideMove::new);
        MOVE.put("GRAVITY", GravityMove::new);
        MOVE.put("DIAGONAL", DiagonalMove::new);

        //vitória
        //"cfg" é o pedaço winCondition do JSON. O MostPointsWin não precisa dele.
        WIN.put("MOST_POINTS", cfg -> new MostPointsWin());
        WIN.put("ALIGNMENT", cfg -> new AlignmentWin(cfg.getQuantity()));
        WIN.put("ELIMINATION", cfg -> new EliminationWin());

        // fim de jogo
        // "win" é a regra de vitória. O BoardFullEnd não precisa dela, o WinOrBoardFullEnd precisa.
        END.put("BOARD_FULL", win -> new BoardFullEnd());
        END.put("WIN_OR_BOARD_FULL", win -> new WinOrBoardFullEnd(win));
        END.put("WIN", win -> new WinEnd(win));


        CAPTURE.put("DRAUGHTS", DraughtsCapture::new);
        PROMOTION.put("REACH_OPPOSITE_END", ReachOppositeEndPromotion::new);
    }

    // Recebe o nome do turno (ex: "ALTERNATE") e devolve a regra criada.
    public static TurnRule createTurn(String name) throws InvalidConfigurationException {
        // procura o nome na lista. Se não estiver lá, vem null (vazio)
        Supplier<TurnRule> receita = TURN.get(name);

        // não achou: o JSON escreveu um nome que não existe
        if (receita == null) {
            throw new InvalidConfigurationException("Regra de turno '" + name + "' não reconhecida.");
        }

        // achou: cria a regra e devolve
        return receita.get();
    }

    public static MoveRule createMove(String name) throws InvalidConfigurationException {
        // procura o nome na lista. Se não estiver lá, vem null (vazio)
        Supplier<MoveRule> receita = MOVE.get(name);

        // não achou: o JSON escreveu um nome que não existe
        if (receita == null) {
            throw new InvalidConfigurationException("Regra de jogada '" + name + "' não reconhecida.");
        }

        // achou: cria a regra e devolve
        return receita.get();
    }

    // Recebe o pedaço winCondition do JSON e devolve a regra de vitória criada.
    public static WinCondition createWin(WinConfig cfg) throws InvalidConfigurationException {
        // procura pelo "type" (ex: "MOST_POINTS")
        Function<WinConfig, WinCondition> receita = WIN.get(cfg.getType());

        // não achou: nome inválido no JSON
        if (receita == null) {
            throw new InvalidConfigurationException("Regra de vitória '" + cfg.getType() + "' não reconhecida.");
        }

        // achou: cria a regra, entregando o pedaço do JSON
        return receita.apply(cfg);
    }

    // Recebe o nome do fim de jogo e a regra de vitória, e devolve a regra de fim criada.
    public static EndCondition createEnd(String name, WinCondition win) throws InvalidConfigurationException {
        // procura o nome na lista
        Function<WinCondition, EndCondition> receita = END.get(name);

        // não achou: nome inválido no JSON
        if (receita == null) {
            throw new InvalidConfigurationException("Regra de fim '" + name + "' não reconhecida.");
        }

        // achou: cria a regra, entregando a regra de vitória
        return receita.apply(win);
    }

    public static CaptureRule createCapture(String name) throws InvalidConfigurationException {
        Supplier<CaptureRule> receita = CAPTURE.get(name);
        if (receita == null) {
            throw new InvalidConfigurationException("Regra de captura '" + name + "' não reconhecida.");
        }
        return receita.get();
    }

    public static PromotionRule createPromotion(String name) throws InvalidConfigurationException {
        Supplier<PromotionRule> receita = PROMOTION.get(name);
        if (receita == null) {
            throw new InvalidConfigurationException("Regra de promoção '" + name + "' não reconhecida.");
        }
        return receita.get();
    }
}