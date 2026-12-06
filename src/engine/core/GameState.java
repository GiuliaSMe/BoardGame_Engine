package engine.core;

//anota o estado da partida: de quem é a vez, se acabou e quem ganhou
//não guarda tabuleiro nem jogadores (isso é do GameManager)
public class GameState{
    private int currentPlayerIndex = 0; //índice no array players, igual ao que a TurnRule devolve
    private boolean finished = false;
    private Player winner = null;       //null = empate (só vale depois que finished for true)
    
    public void setCurrentPlayerIndex(int index){
        this.currentPlayerIndex = index;
    }
    
    //encerra a partida e anota o resultado junto, para nunca existir "terminou" sem resultado
    //winner null = empate
    public void finish(Player winner){
        this.finished = true;
        this.winner = winner;
    }

    public int getCurrentPlayerIndex(){return currentPlayerIndex;}
    public boolean isFinished(){return finished;}
    public Player getWinner(){return winner;}
}