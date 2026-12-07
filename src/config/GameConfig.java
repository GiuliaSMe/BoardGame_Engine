package config;

/**
 * guarda os dados lidos do JSON, como tamanho do tabuleiro, quantidade de players, etc.
 */
public class GameConfig {
    String game;
    BoardConfig board;
    PlayersConfig players;
    RulesConfig rules;
    PieceConfig[] pieces; //TODO: null = cada jogador usa peças DEFAULT

    public static class BoardConfig{
        int rows; 
        int columns;
        String type;
        String playableCells; 

        //getters
        public int getRows(){return this.rows;}
        public int getColumns(){return this.columns;}
        public String getType(){return this.type;}
        public String getPlayableCells(){return this.playableCells;}
    }

    public static class PlayersConfig{
        int count;
        String[] symbols;
        String[] directions; //null = jogadores sem direção de movimento

        //getters
        public int getCount(){return this.count;}
        public String[] getSymbols(){return this.symbols;}
        public String[] getDirections(){return this.directions;}
    }

    public static class RulesConfig{
        String turn;
        String endCondition;
        WinConfig winCondition;
        String move;
        String capture;   
        String promotion; 

        //getters
        public String getTurn(){return this.turn;}
        public String getEndCondition(){return this.endCondition;}
        public WinConfig getWinCondition(){return this.winCondition;}
        public String getMove(){return this.move;}
        public String getCapture(){return this.capture;}
        public String getPromotion(){return this.promotion;}
    }

    public static class WinConfig{
        String type;
        int quantity;

        //getters
        public String getType(){return this.type;}
        public int getQuantity(){return this.quantity;}
    }

    public static class PieceConfig{
        String type;
        String symbol;           
        int player;              //conta a partir de 1 (o loader converte para índice)
        int[][] initialPositions; //cada item é [linha, coluna], a partir de 0

        //getters
        public String getType(){return this.type;}
        public String getSymbol(){return this.symbol;}
        public int getPlayer(){return this.player;}
        public int[][] getInitialPositions(){return this.initialPositions;}
    }

    //getters
    public String getGame(){return this.game;}
    public BoardConfig getBoard(){return this.board;}
    public PlayersConfig getPlayers(){return this.players;}
    public RulesConfig getRules(){return this.rules;}
    public PieceConfig[] getPieces(){return this.pieces;}
}
