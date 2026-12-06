package engine.movement;

//Connect Four: joga em uma coluna 
// a linha quem descobre é a regra de gravidade
public class ColumnMovement extends Movement{
    private final int column;

    public ColumnMovement(int column){
        this.column = column;
    }

    public int getColumn(){return column;}
}