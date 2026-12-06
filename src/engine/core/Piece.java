package engine.core;

//peça no tabuleiro. imutável: para "promover" uma peça, cria-se outra no lugar
public final class Piece {
    private final Player player;
    private final String type;   //texto vindo do JSON ("DEFAULT", "MAN", "KING")
    private final String symbol; //null = usa o símbolo do dono

    //peça que mostra o símbolo do dono
    public Piece(Player player, String type){
        this.player = player;
        this.type = type;
        this.symbol = null;
    }

    //peça com símbolo próprio definido no JSON (ex: dama)
    public Piece(Player player, String type, String symbol){
        this.player = player;
        this.type = type;
        this.symbol = symbol;
    }

    public Player getPlayer(){return player;}
    public String getType(){return type;}

    public String getSymbol(){
        return symbol != null ? symbol : player.getSymbol();
    }
}