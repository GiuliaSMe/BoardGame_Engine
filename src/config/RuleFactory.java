package config;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;  // guarda as instruções e so executa quando chamado
import java.util.function.Function;  // guarda as instruções e devolve um resultado diferente a partir do valor q recebe

import config.GameConfig.WinConfig;
import engine.exceptions.InvalidConfigurationException;
import engine.rules.turn.AlternateTurn;
import engine.rules.turn.ExtraTurnOnScore;
import engine.rules.turn.TurnRule;
import engine.rules.win.*;
import engine.rules.end.*;

// transforma o nome escrito no JSON no objeto da regra.
public class RuleFactory {

    // agenda de turno: nome -> botão que cria a regra (não recebe nada)
    private static final Map<String, Supplier<TurnRule>> TURN = new HashMap<>();

    // agenda de vitória: nome -> botão que recebe a config de vitória (para ler o quantity)
    private static final Map<String, Function<WinConfig, WinCondition>> WIN = new HashMap<>();

    // agenda de fim: nome -> botão que recebe a regra de vitória já criada
    private static final Map<String, Function<WinCondition, EndCondition>> END = new HashMap<>();

    // preenche as agendas (roda uma vez só)
    static {
        // turno
        TURN.put("ALTERNATE", AlternateTurn::new);
        TURN.put("EXTRA_TURN_ON_SCORE", ExtraTurnOnScore::new);

        // vitória (cfg = config de vitória do JSON)
        WIN.put("MOST_POINTS", cfg -> new MostPointsWin());   // não usa o cfg
        // WIN.put("ALIGNMENT", cfg -> new AlignmentWin(cfg.getQuantity()));  ← quando existir

        // fim (win = regra de vitória já criada)
        END.put("BOARD_FULL", win -> new BoardFullEnd());               // não usa o win
        END.put("WIN_OR_BOARD_FULL", win -> new WinOrBoardFullEnd(win)); // usa o win
    }

    // nome do JSON -> regra de turno pronta
    public static TurnRule createTurn(String name) throws InvalidConfigurationException {
        // procura o nome na agenda, se não achar, devolve null
        Supplier<TurnRule> receita = TURN.get(name);

        // nome desconhecido: erro com mensagem
        if (receita == null) {
            throw new InvalidConfigurationException("Regra de turno '" + name + "' não reconhecida.");
        }

        // cria e devolve o objeto
        return receita.get();
    }

    // config de vitória do JSON -> regra de vitória pronta
    public static WinCondition createWin(WinConfig cfg) throws InvalidConfigurationException {
        Function<WinConfig, WinCondition> receita = WIN.get(cfg.getType());

        if (receita == null) {
            throw new InvalidConfigurationException("Regra de vitória '" + cfg.getType() + "' não reconhecida.");
        }

        // apply = aperta o botão entregando a config
        return receita.apply(cfg);
    }

    // nome do JSON + regra de vitória -> regra de fim pronta
    public static EndCondition createEnd(String name, WinCondition win) throws InvalidConfigurationException {
        Function<WinCondition, EndCondition> receita = END.get(name);

        if (receita == null) {
            throw new InvalidConfigurationException("Regra de fim '" + name + "' não reconhecida.");
        }

        // apply = aperta o botão entregando a regra de vitória
        return receita.apply(win);
    }
}