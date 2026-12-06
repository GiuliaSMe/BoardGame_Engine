package engine.movement;

import engine.core.Position;

//Jogo da Velha: joga em uma célula
public class CellMovement extends Movement{
    private final Position target;

    public CellMovement(Position target){
        this.target = target;
    }

    public Position getTarget(){return target;}
}