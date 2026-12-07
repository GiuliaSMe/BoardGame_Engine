package config;

import java.util.HashSet;
import java.util.Set;

import engine.exceptions.InvalidConfigurationException;

// Confere se o JSON lido está completo e faz sentido, antes de montar o jogo.
public class ConfigValidator {

    public static void validate(GameConfig config) throws InvalidConfigurationException {
        // se config for null, fail("o arquivo está vazio.")
        if (config == null){
            fail("o arquivo está vazio");
        }

        // require do game
        require(config.getGame(), "game");

        // ----- tabuleiro -----
        // require do board e do board.type
        require(config.getBoard(), "board");
        require(config.getBoard().getType(), "board.type");
        // se rows OU columns forem <= 0, fail
        if(config.getBoard().getRows() <=0 || config.getBoard().getColumns() <=0){
        fail("board.rows e board.columns precisam ser maior que 0, tente novamente!");
        }

        // ----- jogadores -----
        // require do players e dos symbols
        require(config.getPlayers(), "players");
        String[] symbols = config.getPlayers().getSymbols();
        require(symbols, "players.symbols");
        // complete: se count < 1, fail(...)
        if(config.getPlayers().getCount()<1){
            fail("O seu jogo precisa de pelo menos 1 jogador");
        }
        //se count for diferente da quantidade de symbols, fail
        if (config.getPlayers().getCount() != symbols.length) {
            fail("players.count é " + config.getPlayers().getCount()
                 + ", mas há " + symbols.length + " símbolos.");
        }
        // símbolos repetidos: o Set não aceita repetidos, então se add() der false, já tinha
        Set<String> seen = new HashSet<>();
        for (String s : symbols) {
            if (!seen.add(s)) {
                fail("o símbolo '" + s + "' está repetido em players.symbols.");
            }
        }
        // ----- regras -----
        // require do rules, move, turn, endCondition, winCondition e winCondition.type
        require(config.getRules(), "rules");
        require(config.getRules().getMove(), "rules.move");
        require(config.getRules().getTurn(), "rules.turn");
        require(config.getRules().getEndCondition(), "rules.endCondition");
        require(config.getRules().getWinCondition(), "rules.winCondition");
        require(config.getRules().getWinCondition().getType(), "rules.winCondition.type");

        // ----- consistência: os campos precisam fazer sentido juntos-----
        String winType = config.getRules().getWinCondition().getType();
        int quantity = config.getRules().getWinCondition().getQuantity();
        int rows = config.getBoard().getRows();
        int columns = config.getBoard().getColumns();

        // alinhamento precisa de uma quantidade positiva
        if ("ALIGNMENT".equals(winType) && quantity <= 0) {
            fail("rules.winCondition.quantity precisa ser maior que 0 para o alinhamento.");
        }

        // não dá para alinhar mais peças do que cabem no tabuleiro
        if ("ALIGNMENT".equals(winType) && quantity > rows && quantity > columns) {
            fail("não é possível alinhar " + quantity + " peças num tabuleiro "
                 + rows + "x" + columns + ".");
        }

        // jogada de parede só funciona em tabuleiro com paredes
        String move = config.getRules().getMove();
        String boardType = config.getBoard().getType();
        if ("WALL_ON_CELL_SIDE".equals(move) && !"WALLS".equals(boardType)) {
            fail("a jogada WALL_ON_CELL_SIDE precisa de um tabuleiro do tipo WALLS.");
        }


    }

    // se o valor estiver faltando (null), dá erro dizendo qual campo
    private static void require(Object value, String field) throws InvalidConfigurationException {
        if (value == null) {
            fail("o campo '" + field + "' está faltando.");
        }
    }

    // atalho para lançar o erro com o começo da mensagem padronizado
    private static void fail(String reason) throws InvalidConfigurationException {
        throw new InvalidConfigurationException("Configuração inválida: " + reason);
    }
}