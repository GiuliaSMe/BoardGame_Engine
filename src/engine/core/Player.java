package engine.core;

import java.util.HashMap;
import java.util.Map;

public class Player{
    //atributos
    private String symbol; //simbolo q aparece na celula ocupada e identifica o jogador
    private int id; //posição do jogador no array players (começa em 0)
    private int points = 0; //todo jogador tem contador; só alguns jogos usam
    private Direction direction; //para onde o jogador "olha"; null = jogo sem direção
    private Map<String, String> pieceSymbols = new HashMap<>(); //tipo de peça -> símbolo próprio (ex: "KING" -> "X")

    //construtores
    public Player(String symbol, int id){
        this.symbol = symbol;
        this.id = id;
        this.direction = null;
    }

    public Player(String symbol, int id, Direction direction){
        this.symbol = symbol;
        this.id = id;
        this.direction = direction;
    }

    public void addPoints(int pointAmount){this.points += pointAmount;}
    public void setPieceSymbol(String type, String symbol){this.pieceSymbols.put(type, symbol);}

    //getters
    public int getPoints(){return this.points;}
    public int getId(){return this.id;}
    public String getSymbol(){return this.symbol;}
    public Direction getDirection(){return this.direction;}
    public String getPieceSymbol(String type){return this.pieceSymbols.get(type);}//null = esse tipo não tem símbolo próprio (usa o do jogador)
}