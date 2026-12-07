import java.io.File;
import java.util.Arrays;
import java.util.Scanner;

import config.GameConfig;
import config.GameFactory;
import config.GameLoader;
import engine.core.GameManager;
import engine.exceptions.InvalidConfigurationException;
import ui.UiManager;

//recepção: lista os JSONs de games/, entrega o escolhido à engine e volta ao menu quando a partida acaba
//não conhece nenhum jogo pelo nome
public class Main {
    private static final String GAMES_FOLDER = "games";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in); //um só para o programa inteiro
        UiManager ui = new UiManager(scanner);

        while (true) {
            String[] files = listGames();
            if (files.length == 0) {
                System.out.println("Nenhum jogo (.json) encontrado na pasta '" + GAMES_FOLDER + "'.");
                return;
            }

            int choice = ui.askGameChoice(titles(files));            
            if (choice == 0) {
                System.out.println("Até a próxima!");
                return;
            }
            runGame(GAMES_FOLDER + "/" + files[choice - 1], ui);
        }
    }

    //nomes dos arquivos .json da pasta, em ordem alfabética (vazio se a pasta não existir)
    private static String[] listGames() {
        File[] found = new File(GAMES_FOLDER).listFiles((dir, name) -> name.toLowerCase().endsWith(".json"));
        if (found == null) {return new String[0];}

        String[] names = new String[found.length];
        for (int i = 0; i < found.length; i++) {
            names[i] = found[i].getName();
        }
        Arrays.sort(names);
        return names;
    }

    //carrega, monta e joga; se a configuração for inválida, explica e volta ao menu
    private static void runGame(String path, UiManager ui) {
        try {
            GameConfig config = GameLoader.load(path);
            GameManager game = GameFactory.create(config, ui);
            System.out.println("\nJogo: " + config.getGame() + "\n");
            game.play();
        } catch (InvalidConfigurationException e) {
            System.out.println("\nErro ao carregar o jogo:\n\n" + e.getMessage());
        } catch (Exception e){
            System.out.println("\nErro inesperado:\n\n" + e.getMessage());
        }
    }

    //"jogo_da_velha.json" -> "jogo_da_velha"
    private static String[] titles(String[] files) {
        String[] titles = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            titles[i] = files[i].substring(0, files[i].length() - ".json".length());
        }
        return titles;
    }
}