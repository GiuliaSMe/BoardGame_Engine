package config; 

import java.util.HashMap;          
import java.util.Map;                
import java.util.function.Supplier;  // guarda as instruções e so executa quando chamado

import engine.exceptions.InvalidConfigurationException; 
import engine.rules.turn.AlternateTurn;                
import engine.rules.turn.ExtraTurnOnScore;              
import engine.rules.turn.TurnRule;                     

// transforma o nome escrito no JSON no objeto da regra.
public class RuleFactory {

    private static final Map<String, Supplier<TurnRule>> TURN = new HashMap<>();

    // preenche a agenda
    static {
        TURN.put("ALTERNATE", AlternateTurn::new);
        TURN.put("EXTRA_TURN_ON_SCORE", ExtraTurnOnScore::new);
    }

    // Recebe o nome do JSON e devolve a regra pronta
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
}