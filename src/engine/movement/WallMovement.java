package engine.movement;

import engine.core.Position;

public class WallMovement extends Movement{
    private final Position cell;
    private final char side; //'u', 'd', 'l' ou 'r'

    public WallMovement(Position cell, char side){
        this.cell = cell;
        this.side = side;
    }

    public Position getCell(){return cell;}
    public char getSide(){return side;}
}