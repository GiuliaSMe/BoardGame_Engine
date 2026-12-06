package engine.movement;

import engine.core.Position;

//Damas: tira a peça daqui e leva até ali
public class PieceMovement extends Movement{
    private final Position from;
    private final Position to;

    public PieceMovement(Position from, Position to){
        this.from = from;
        this.to = to;
    }

    public Position getFrom(){return from;}
    public Position getTo(){return to;}
}