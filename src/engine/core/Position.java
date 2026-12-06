package engine.core;

//endereço de uma casa do tabuleiro. imutável: depois de criada, não muda
//não valida se a posição existe, quem confere isso é o Board (cellExists)
public final class Position {
    private final int row;
    private final int column;

    public Position(int row, int column){
        this.row = row;
        this.column = column;
    }

    public int getRow(){return row;}
    public int getColumn(){return column;}


    //útil para mensagens de erro, ex: "posição (2, 3) inválida"
    @Override public String toString(){return "(" + row + ", " + column + ")";}
}