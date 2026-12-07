package ui.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

//desenha o tabuleiro: moldura de madeira, casas, paredes, peças e números das linhas/colunas
//também avisa onde o jogador clicou (linha, coluna e, no tabuleiro de paredes, o lado)
class BoardView extends JComponent {

    //o que fazer quando o jogador clica numa casa; side = 'u','d','l','r' ou null se não for tabuleiro de paredes
    interface ClickListener {
        void clicked(int row, int column, Character side);
    }

    private static final int FRAME = 34;   //largura da moldura (onde ficam os números)
    private static final int MAX_CELL = 140;

    private BoardSnapshot snap;
    private ClickListener listener;
    private boolean clickable = false;
    private boolean lettersOnly = false; //true = desenha só a letra, sem a peça redonda

    //casa (e lado) embaixo do mouse, para acender
    private int hoverRow = -1;
    private int hoverColumn = -1;
    private Character hoverSide = null;

    private final List<Point> selected = new ArrayList<>(); //casas já clicadas nesta jogada (x = coluna, y = linha)
    private String resultText = null;                        //texto de fim de jogo por cima do tabuleiro

    //medidas calculadas no último desenho
    private int cell;
    private int originX;
    private int originY;

    BoardView() {
        setOpaque(false);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {updateHover(e.getX(), e.getY());}
            @Override public void mouseExited(MouseEvent e) {updateHover(-1, -1);}
            @Override public void mouseClicked(MouseEvent e) {handleClick(e.getX(), e.getY());}
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    void setSnapshot(BoardSnapshot snap) {this.snap = snap; repaint();}
    void setClickListener(ClickListener listener) {this.listener = listener;}
    void setLettersOnly(boolean lettersOnly) {this.lettersOnly = lettersOnly; repaint();}

    void setClickable(boolean clickable) {
        this.clickable = clickable;
        setCursor(Cursor.getPredefinedCursor(clickable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    void addSelected(int row, int column) {selected.add(new Point(column, row)); repaint();}
    void clearSelected() {selected.clear(); repaint();}
    void setResult(String text) {this.resultText = text; repaint();}

    //----- mouse -----

    private void updateHover(int x, int y) {
        int[] hit = hit(x, y);
        hoverRow = hit == null ? -1 : hit[0];
        hoverColumn = hit == null ? -1 : hit[1];
        hoverSide = hit == null ? null : sideAt(x, y, hit[0], hit[1]);
        repaint();
    }

    private void handleClick(int x, int y) {
        if (!clickable || listener == null) {return;}
        int[] hit = hit(x, y);
        if (hit == null) {return;}
        listener.clicked(hit[0], hit[1], sideAt(x, y, hit[0], hit[1]));
    }

    //qual casa está no ponto (x, y)? devolve {linha, coluna} ou null se for fora do tabuleiro
    private int[] hit(int x, int y) {
        if (snap == null || cell == 0) {return null;}
        int column = Math.floorDiv(x - originX, cell);
        int row = Math.floorDiv(y - originY, cell);
        if (row < 0 || column < 0 || row >= snap.rows || column >= snap.columns) {return null;}
        return new int[] {row, column};
    }

    //no tabuleiro de paredes, o lado da casa mais perto do mouse
    private Character sideAt(int x, int y, int row, int column) {
        if (snap == null || !snap.hasWalls) {return null;}
        double fx = (x - originX) / (double) cell - column;
        double fy = (y - originY) / (double) cell - row;
        double[] distance = {fy, 1 - fy, fx, 1 - fx}; //cima, baixo, esquerda, direita
        int best = 0;
        for (int s = 1; s < 4; s++) {
            if (distance[s] < distance[best]) {best = s;}
        }
        return BoardSnapshot.SIDES[best];
    }

    //----- desenho -----

    @Override protected void paintComponent(Graphics g) {
        if (snap == null) {return;}
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        //tamanho da casa para o tabuleiro caber no espaço
        int usableW = getWidth() - 2 * FRAME - 16;
        int usableH = getHeight() - 2 * FRAME - 16;
        cell = Math.max(12, Math.min(MAX_CELL, Math.min(usableW / snap.columns, usableH / snap.rows)));
        int boardW = cell * snap.columns;
        int boardH = cell * snap.rows;
        originX = (getWidth() - boardW) / 2;
        originY = (getHeight() - boardH) / 2;

        paintFrame(g2, boardW, boardH);
        if (snap.hasWalls) {paintWallsBoard(g2);} else {paintGrid(g2);}
        paintCoordinates(g2);
        if (resultText != null) {paintResult(g2, boardW, boardH);}

        g2.dispose();
    }

    //moldura de madeira com sombra e filete dourado
    private void paintFrame(Graphics2D g2, int boardW, int boardH) {
        int fx = originX - FRAME;
        int fy = originY - FRAME;
        int fw = boardW + 2 * FRAME;
        int fh = boardH + 2 * FRAME;

        g2.setColor(Theme.alpha(Color.BLACK, 140));
        g2.fillRoundRect(fx + 6, fy + 12, fw, fh, 18, 18);

        g2.setPaint(new GradientPaint(fx, fy, Theme.WOOD_LIGHT, fx + fw, fy + fh, Theme.WOOD_DEEP));
        g2.fillRoundRect(fx, fy, fw, fh, 18, 18);

        g2.setClip(new java.awt.geom.RoundRectangle2D.Float(fx, fy, fw, fh, 18, 18));
        Backdrop.paintGrain(g2, fw, fh, fx, fy, 30);
        g2.setClip(null);

        g2.setStroke(new BasicStroke(1.2f));
        g2.setColor(Theme.alpha(Theme.GOLD_BRIGHT, 90));
        g2.drawRoundRect(fx + 2, fy + 2, fw - 5, fh - 5, 16, 16);

        //filete dourado em volta das casas
        //(no tabuleiro de paredes não: ele pareceria uma parede já colocada)
        if (snap.hasWalls) {return;}
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(Theme.GOLD);
        g2.drawRect(originX - 4, originY - 4, boardW + 7, boardH + 7);
    }

    //tabuleiro de casas (Jogo da Velha, Connect Four, Damas): xadrez marfim e nogueira
    private void paintGrid(Graphics2D g2) {
        for (int r = 0; r < snap.rows; r++) {
            for (int c = 0; c < snap.columns; c++) {
                int x = originX + c * cell;
                int y = originY + r * cell;
                Color base = (r + c) % 2 == 0 ? Theme.SQUARE_LIGHT : Theme.SQUARE_DARK;
                g2.setPaint(new GradientPaint(x, y, base, x + cell, y + cell, base.darker()));
                g2.fillRect(x, y, cell, cell);

                if (clickable && r == hoverRow && c == hoverColumn) {
                    g2.setColor(Theme.alpha(Theme.GOLD_BRIGHT, 70));
                    g2.fillRect(x, y, cell, cell);
                }
                if (isSelected(r, c)) {
                    g2.setStroke(new BasicStroke(Math.max(2f, cell * 0.06f)));
                    g2.setColor(Theme.GOLD_BRIGHT);
                    g2.drawRect(x + 3, y + 3, cell - 7, cell - 7);
                }
                paintPiece(g2, r, c, x, y);
            }
        }
    }

    //tabuleiro de paredes (Liga dos Pontos): pinos de latão nos cantos e paredes douradas
    private void paintWallsBoard(Graphics2D g2) {
        int boardW = cell * snap.columns;
        int boardH = cell * snap.rows;
        g2.setPaint(new GradientPaint(originX, originY, Theme.FELT, originX + boardW, originY + boardH, Theme.WOOD_DEEP));
        g2.fillRect(originX, originY, boardW, boardH);

        //casas fechadas ficam com a peça do dono
        for (int r = 0; r < snap.rows; r++) {
            for (int c = 0; c < snap.columns; c++) {
                paintPiece(g2, r, c, originX + c * cell, originY + r * cell);
            }
        }

        //paredes já colocadas
        float thick = Math.max(4f, cell * 0.11f);
        g2.setStroke(new BasicStroke(thick, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int r = 0; r < snap.rows; r++) {
            for (int c = 0; c < snap.columns; c++) {
                for (int s = 0; s < 4; s++) {
                    if (snap.walls[r][c][s]) {
                        g2.setColor(Theme.GOLD);
                        drawSide(g2, r, c, s);
                    }
                }
            }
        }

        //parede embaixo do mouse, transparente
        if (clickable && hoverRow >= 0 && hoverSide != null) {
            int s = new String(BoardSnapshot.SIDES).indexOf(hoverSide);
            if (!snap.walls[hoverRow][hoverColumn][s]) {
                g2.setColor(Theme.alpha(Theme.GOLD_BRIGHT, 120));
                drawSide(g2, hoverRow, hoverColumn, s);
            }
        }

        //pinos de latão em cada canto
        int stud = Math.max(6, (int) (cell * 0.16));
        for (int r = 0; r <= snap.rows; r++) {
            for (int c = 0; c <= snap.columns; c++) {
                int x = originX + c * cell;
                int y = originY + r * cell;
                g2.setColor(Theme.alpha(Color.BLACK, 120));
                g2.fillOval(x - stud / 2 + 1, y - stud / 2 + 2, stud, stud);
                g2.setPaint(new GradientPaint(x - stud / 2, y - stud / 2, Theme.GOLD_BRIGHT, x + stud / 2, y + stud / 2, Theme.WOOD_LIGHT));
                g2.fillOval(x - stud / 2, y - stud / 2, stud, stud);
            }
        }
    }

    //linha de um lado da casa: 0=cima, 1=baixo, 2=esquerda, 3=direita
    private void drawSide(Graphics2D g2, int r, int c, int side) {
        int x = originX + c * cell;
        int y = originY + r * cell;
        switch (side) {
            case 0: g2.drawLine(x, y, x + cell, y); break;
            case 1: g2.drawLine(x, y + cell, x + cell, y + cell); break;
            case 2: g2.drawLine(x, y, x, y + cell); break;
            default: g2.drawLine(x + cell, y, x + cell, y + cell); break;
        }
    }

    private void paintPiece(Graphics2D g2, int r, int c, int x, int y) {
        if (snap.symbols[r][c] == null) {return;}
        if (lettersOnly) {
            PiecePainter.paintLetter(g2, x + cell / 2, y + cell / 2, cell * 0.62f, snap.owners[r][c], snap.symbols[r][c]);
            return;
        }
        int radius = (int) (cell * 0.36);
        PiecePainter.paint(g2, x + cell / 2, y + cell / 2, radius, snap.owners[r][c], snap.symbols[r][c], snap.kings[r][c]);
    }

    private boolean isSelected(int r, int c) {
        for (Point p : selected) {
            if (p.y == r && p.x == c) {return true;}
        }
        return false;
    }

    //números das colunas (em cima) e das linhas (à esquerda), dourados, na moldura
    private void paintCoordinates(Graphics2D g2) {
        g2.setFont(Theme.serif(Font.BOLD, Math.min(16f, Math.max(10f, cell * 0.24f))));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.GOLD_BRIGHT);
        for (int c = 0; c < snap.columns; c++) {
            String text = String.valueOf(c);
            int x = originX + c * cell + (cell - fm.stringWidth(text)) / 2;
            g2.drawString(text, x, originY - FRAME / 2 + fm.getAscent() / 2 - 3);
        }
        for (int r = 0; r < snap.rows; r++) {
            String text = String.valueOf(r);
            int y = originY + r * cell + (cell + fm.getAscent()) / 2 - 2;
            g2.drawString(text, originX - FRAME / 2 - fm.stringWidth(text) / 2 - 2, y);
        }
    }

    //fim de jogo: escurece o tabuleiro e escreve o resultado em dourado
    private void paintResult(Graphics2D g2, int boardW, int boardH) {
        g2.setColor(Theme.alpha(Theme.BG_DARK, 185));
        g2.fillRect(originX - 4, originY - 4, boardW + 8, boardH + 8);

        g2.setFont(Theme.title(Math.min(40f, Math.max(18f, boardW / 13f))));
        FontMetrics fm = g2.getFontMetrics();
        int tx = originX + (boardW - fm.stringWidth(resultText)) / 2;
        int ty = originY + boardH / 2 + fm.getAscent() / 3;
        g2.setColor(Theme.alpha(Color.BLACK, 160));
        g2.drawString(resultText, tx + 2, ty + 3);
        g2.setColor(Theme.GOLD_BRIGHT);
        g2.drawString(resultText, tx, ty);
    }
}
