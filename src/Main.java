import config.GameConfig;
import config.GameLoader;
import engine.exceptions.InvalidConfigurationException;
import java.util.Scanner;
import config.GameFactory;
import engine.core.GameManager;
import ui.UiManager;

// carrega o JSON, monta o jogo e roda a partida.
public class Main {
    public static void main(String[] args) {
        try {
            GameConfig config = GameLoader.load("games/liga_pontos.json");
            UiManager ui = new UiManager(new Scanner(System.in));
            GameManager game = GameFactory.create(config, ui);
            game.play();

        } catch (InvalidConfigurationException e) {
            System.out.println("Erro na configuração -> " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Erro inesperado -> " + e.getMessage());
        } 

    }
}