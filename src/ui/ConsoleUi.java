package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import engine.board.Board;
import engine.core.Player;
import engine.exceptions.InvalidMoveException;
import engine.movement.Movement;
import engine.rules.move.MoveRule;

//versão de terminal da interface: lê do teclado e escreve no console
public class ConsoleUi implements UiManager{
    private Scanner scanner;

    public ConsoleUi(Scanner scanner){
        this.scanner = scanner;
    }

    @Override public void showBoard(Board board, Player[] players){
        if (anyPoints(players)){showScore(players);}
        System.out.println(board.getBoard());
    }

    //o placar só aparece quando alguém já pontuou (Jogo da Velha nunca mostra)
    private boolean anyPoints(Player[] players){
        for (Player p : players){
            if (p.getPoints() > 0){return true;}
        }
        return false;
    }

    private void showScore(Player[] players){
        List<String> symbols = new ArrayList<>();
        List<String> points = new ArrayList<>();
        for (Player p : players){
            symbols.add(p.getSymbol());
            points.add(String.valueOf(p.getPoints()));
        }
        System.out.println("\nScore:");
        System.out.println("    " + String.join(" | ", symbols));
        System.out.println("    " + String.join(" | ", points));
        System.out.println();
    }

    //faz as perguntas que a regra mandar e devolve o Movement que a regra montar
    //a tela não sabe o que "Linha" ou "Coluna" significam, só repete
    @Override public Movement askMovement(Player player, MoveRule moveRule) throws InvalidMoveException {
        System.out.printf("Vez de %s   (digite 'menu' para voltar ao menu)\n\n", player.getSymbol());

        List<String> answers = new ArrayList<>();

        for (String question : moveRule.requiredInputs()){
            System.out.print(question + ": ");
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("menu")) {throw new BackToMenuException();} //sai da partida
            answers.add(answer);
        }
        return moveRule.buildMovement(answers);
    }

    @Override public void showError(String errorText){
        System.out.println(errorText);
    }

    @Override public void showDraw(){
        System.out.println("\nFim de jogo! Empate.");
    }

    //só fala de pontos se o vencedor tem algum (no Jogo da Velha não tem)
    @Override public void showWinner(Player player){
        if (player.getPoints() > 0){
            System.out.printf("\nFim de jogo! %s venceu com %d pontos.\n", player.getSymbol(), player.getPoints());
        } else {
            System.out.printf("\nFim de jogo! %s venceu.\n", player.getSymbol());
        }
    }

    //mostra o menu de jogos e repete até vir um número válido (0 = sair)
    //recebe só os títulos; a tela não sabe de onde eles vêm
    @Override public int askGameChoice(String[] titles){
        while (true) {
            System.out.println("\n================================");
            System.out.println("          BOARD ENGINE");
            System.out.println("================================\n");
            System.out.println("Selecione o jogo:\n");
            for (int i = 0; i < titles.length; i++) {
                System.out.println((i + 1) + " - " + titles[i]);
            }
            System.out.println("0 - Sair\n");
            System.out.print("Opção: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= 0 && choice <= titles.length) {return choice;}
            } catch (NumberFormatException e) {
                //cai no "Opção inválida" abaixo
            }
            showError("\nOpção inválida.");
        }
    }
}