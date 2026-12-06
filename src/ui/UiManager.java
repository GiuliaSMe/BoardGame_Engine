package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import engine.board.Board;
import engine.core.Player;
import engine.exceptions.InvalidMoveException;
import engine.movement.Movement;
import engine.rules.move.MoveRule;

public class UiManager{
    private Scanner scanner;

    public UiManager(Scanner scanner){
        this.scanner = scanner;
    }

    public void showBoard(Board board, Player[] players){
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
    public Movement askMovement(Player player, MoveRule moveRule) throws InvalidMoveException {
        System.out.printf("Vez de %s\n\n", player.getSymbol());

        List<String> answers = new ArrayList<>();
        
        for (String question : moveRule.requiredInputs()){
            System.out.print(question + ": ");
            answers.add(scanner.nextLine().trim());
        }
        return moveRule.buildMovement(answers);
    }

    public void showError(String errorText){
        System.out.println(errorText);
    }

    public void showDraw(){
        System.out.println("\nFim de jogo! Empate.");
    }

    //só fala de pontos se o vencedor tem algum (no Jogo da Velha não tem)
    public void showWinner(Player player){
        if (player.getPoints() > 0){
            System.out.printf("\nFim de jogo! %s venceu com %d pontos.\n", player.getSymbol(), player.getPoints());
        } else {
            System.out.printf("\nFim de jogo! %s venceu.\n", player.getSymbol());
        }
    }
}