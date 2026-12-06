package engine.board;

import engine.core.*;

public abstract class Board{    
    protected  int columns; 
    protected int rows;
    protected Piece[][] matrixOcupied; 

    //construtor
    public Board(int rows, int columns){
        this.rows = rows;
        this.columns = columns;
        this.matrixOcupied = new Piece[rows][columns]; 
    }

    /**
     * verifica se a celula existe
     * @return boolean
     */
    public boolean cellExists(Position position){
        int row = position.getRow();
        int column = position.getColumn();
        if ((row > (this.rows-1)) || (column > (this.columns-1))){return false;}
        else if ((row < 0) || (column < 0)){return false;}
        else {return true;}
    }

    /**
     * verifica se a celula está ocupada
     * @return boolean
     */
    public boolean isCellOcupied(Position position){
        return getPiece(position) != null;
    }

    /**
     * checa se o ta buleiro está completo
     * @return boolean
    */
    public boolean isBoardFull(){
        boolean full = true;
        for (int l = 0; l < rows; l++){
            for (int c = 0; c < columns; c++){
                if (matrixOcupied[l][c] == null){full = false;}
            }
        }
        return full;
    }

    //getters
    public int getRows(){return this.rows;}
    public int getColumns(){return this.columns;}
    public abstract String getBoard();

    //devolve a peça da celula, ou null se estiver vazia
    public Piece getPiece(Position position){
        return matrixOcupied[position.getRow()][position.getColumn()];
    }

    //colocar uma peça na celula (a regra confere antes se a celula existe)
    public void setPiece(Position position, Piece piece){
        matrixOcupied[position.getRow()][position.getColumn()] = piece;
    }

    //tirar a peça da celula (usado para mover e capturar nas Damas)
    public void removePiece(Position position){
        matrixOcupied[position.getRow()][position.getColumn()] = null;
    }
}