import java.awt.GraphicsEnvironment;
import java.io.File;
import java.util.Arrays;
import java.util.Scanner;

import config.GameConfig;
import config.GameFactory;
import config.GameLoader;
import engine.core.GameManager;
import engine.exceptions.InvalidConfigurationException;
import ui.BackToMenuException;
import ui.ConsoleUi;
import ui.UiManager;
import ui.swing.SwingUi;

//recepção: lista os JSONs de games/, entrega o escolhido à engine e volta ao menu quando a partida acaba
//não conhece nenhum jogo pelo nome
public class Main {
    private static final String GAMES_FOLDER = "games";

    public static void main(String[] args) {
        UiManager ui = chooseUi(args);

        while (true) {
            String[] files = listGames();
            if (files.length == 0) {
                ui.showError("Nenhum jogo (.json) encontrado na pasta '" + GAMES_FOLDER + "'.");
                return;
            }

            int choice = ui.askGameChoice(titles(files));
            if (choice == 0) {
                System.out.println("Até a próxima!");
                ui.close();
                return;
            }
            runGame(GAMES_FOLDER + "/" + files[choice - 1], ui);
        }
    }

    //janela por padrão; "--terminal" (ou computador sem tela) usa a versão de texto
    private static UiManager chooseUi(String[] args) {
        boolean terminal = Arrays.asList(args).contains("--terminal") || GraphicsEnvironment.isHeadless();
        if (terminal) {
            return new ConsoleUi(new Scanner(System.in)); //um Scanner só para o programa inteiro
        }
        return new SwingUi();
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
        } catch (BackToMenuException e) {
            //o jogador saiu no meio da partida: não é erro, só volta ao menu
        } catch (InvalidConfigurationException e) {
            ui.showError("\nErro ao carregar o jogo:\n\n" + e.getMessage());
        } catch (Exception e){
            ui.showError("\nErro inesperado:\n\n" + e.getMessage());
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