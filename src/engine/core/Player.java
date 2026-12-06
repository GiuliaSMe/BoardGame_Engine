package engine.core;

public class Player{
    //atributos
    private String symbol; //simbolo q aparece na celula ocupada e identifica o jogador
    private int id; //posição do jogador no array players (começa em 0)
    private int points = 0; //todo jogador tem contador; só alguns jogos usam

    //construtor
    public Player(String symbol, int id){
        this.symbol = symbol;
        this.id = id;
    }

    public void addPoints(int pointAmount){this.points += pointAmount;}

    //getters
    public int getPoints(){return this.points;}
    public int getId(){return this.id;}
    public String getSymbol(){return this.symbol;}
}