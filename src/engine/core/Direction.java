package engine.core;

import engine.exceptions.InvalidConfigurationException;

//para onde o jogador "olha": define o que é "para frente" para ele
//a linha 0 é o topo do desenho, então DOWN aumenta a linha e UP diminui
public enum Direction {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    private final int rowStep;
    private final int columnStep;

    Direction(int rowStep, int columnStep){
        this.rowStep = rowStep;
        this.columnStep = columnStep;
    }

    public int getRowStep(){return rowStep;}
    public int getColumnStep(){return columnStep;}

    //texto do JSON -> direção; texto desconhecido vira erro com mensagem
    public static Direction fromText(String text) throws InvalidConfigurationException {
        for (Direction d : values()) {
            if (d.name().equals(text)) {return d;}
        }
        throw new InvalidConfigurationException("Direção '" + text + "' não reconhecida. Use UP, DOWN, LEFT ou RIGHT.");
    }
}