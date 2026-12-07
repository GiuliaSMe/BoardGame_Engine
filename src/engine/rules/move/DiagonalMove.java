package engine.rules.move;

import java.util.List;
import java.util.ArrayList;

import engine.board.Board;
import engine.core.*;
import engine.exceptions.InvalidMoveException;
import engine.movement.Movement;
import engine.movement.PieceMovement;

//Damas: movimento diagonal e captura simples
//MAN anda 1 casa para frente e captura (pulando 1 peça adversária) para frente ou para trás
//KING anda qualquer distância e captura uma peça adversária no caminho
//captura é opcional e não encadeia (captura múltipla e obrigatória ficam para depois)
//MAN que chega à fileira final do adversário vira KING (promoção)
public class DiagonalMove implements MoveRule{

    @Override public List<String> requiredInputs(){
        return List.of("Linha de origem", "Coluna de origem", "Linha de destino", "Coluna de destino");
    }

    //só converte texto em número; quem confere o resto é o isValid
    @Override public Movement buildMovement(List<String> answers) throws InvalidMoveException {
        Position from = new Position(toInt(answers.get(0), "Linha de origem"), toInt(answers.get(1), "Coluna de origem"));
        Position to = new Position(toInt(answers.get(2), "Linha de destino"), toInt(answers.get(3), "Coluna de destino"));
        return new PieceMovement(from, to);
    }

    @Override public boolean isValid(Board board, Movement move, Player player){
        if (!(move instanceof PieceMovement)){return false;}
        PieceMovement m = (PieceMovement) move;
        Position from = m.getFrom();
        Position to = m.getTo();

        if (!board.cellExists(from) || !board.cellExists(to)){return false;}

        Piece piece = board.getPiece(from);
        if (piece == null || piece.getPlayer() != player){return false;} //tem que ser peça do jogador da vez
        if (board.isCellOcupied(to)){return false;} //a celula de destino nao pode estar ocupada

        int toRow = to.getRow() - from.getRow();
        int toColumn = to.getColumn() - from.getColumn();
        if (toRow == 0 || Math.abs(toRow) != Math.abs(toColumn)){return false;} //tem que ser diagonal

        //peças que estão no caminho entre a origem e o destino
        List<Position> between = occupiedBetween(board, from, toRow, toColumn);

        if (piece.getType().equals("MAN")){
            if (Math.abs(toRow) == 1){return isForward(player, toRow, toColumn);} //andar: só para frente
            if (Math.abs(toRow) == 2){return between.size() == 1 && isOpponent(board, between.get(0), player);} //capturar: frente ou trás
            return false;
        }
        if (piece.getType().equals("KING")){
            if (between.isEmpty()){return true;} //andar
            return between.size() == 1 && isOpponent(board, between.get(0), player); //capturar uma só
        }
        return false;
    }

    //devolve true se capturou (a captura soma 1 ponto)
    @Override public boolean apply(Board board, Movement move, Player player){
        PieceMovement m = (PieceMovement) move;
        int dRow = m.getTo().getRow() - m.getFrom().getRow();
        int dColumn = m.getTo().getColumn() - m.getFrom().getColumn();

        //o isValid já garantiu que no caminho tem no máximo uma peça, e é do adversário
        List<Position> between = occupiedBetween(board, m.getFrom(), dRow, dColumn);

        Piece piece = board.getPiece(m.getFrom());
        board.removePiece(m.getFrom());
        board.setPiece(m.getTo(), promoteIfNeeded(board, piece, m.getTo(), player));

        if (between.isEmpty()){return false;}
        board.removePiece(between.get(0));
        player.addPoints(1);
        return true;
    }

    //para frente = no sentido para onde o jogador olha
    private boolean isForward(Player player, int toRow, int toColumn){
        Direction direction = player.getDirection();
        if (direction == null){
            throw new IllegalStateException("DIAGONAL exige 'directions' em players.");
        }
        return toRow * direction.getRowStep() + toColumn * direction.getColumnStep() > 0;
    }

    //casas ocupadas entre a origem e o destino (sem contar nenhuma das duas)
    private List<Position> occupiedBetween(Board board, Position from, int toRow, int toColumn){
        List<Position> found = new ArrayList<>();
        int stepRow = Integer.signum(toRow);
        int stepColumn = Integer.signum(toColumn);
        for (int i = 1; i < Math.abs(toRow); i++){
            Position p = new Position(from.getRow() + i * stepRow, from.getColumn() + i * stepColumn);
            if (board.isCellOcupied(p)){found.add(p);}
        }
        return found;
    }

    //a peça dessa casa é de outro jogador?
    private boolean isOpponent(Board board, Position position, Player player){
        return board.getPiece(position).getPlayer() != player;
    }

    private int toInt(String text, String field) throws InvalidMoveException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidMoveException(field + " deve ser um número.");
        }
    }

    //MAN que chegou à fileira final vira KING do mesmo dono; as outras peças seguem iguais
    private Piece promoteIfNeeded(Board board, Piece piece, Position to, Player player){
        if (!piece.getType().equals("MAN") || !reachedEnd(board, to, player.getDirection())){return piece;}

        String symbol = player.getPieceSymbol("KING"); //null = usa o símbolo do jogador
        return symbol != null ? new Piece(player, "KING", symbol) : new Piece(player, "KING");
    }

    //fileira final = a borda do tabuleiro para onde o jogador olha
    private boolean reachedEnd(Board board, Position to, Direction direction){
        if (direction == null){return false;}
        if (direction.getRowStep() > 0){return to.getRow() == board.getRows() - 1;}
        if (direction.getRowStep() < 0){return to.getRow() == 0;}
        if (direction.getColumnStep() > 0){return to.getColumn() == board.getColumns() - 1;}
        return to.getColumn() == 0;
    }
}