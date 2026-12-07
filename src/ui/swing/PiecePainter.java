package ui.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Point2D;

//desenha uma peça redonda de madeira (como as de dama), com o símbolo do jogador no meio
final class PiecePainter {

    private PiecePainter() {}

    //(cx, cy) = centro da peça, radius = raio, king = desenha o anel dourado da dama
    static void paint(Graphics2D g2, int cx, int cy, int radius, int playerId, String symbol, boolean king) {
        Color face = Theme.pieceFace(playerId);
        Color rim = Theme.pieceRim(playerId);

        //sombra embaixo da peça
        g2.setColor(Theme.alpha(Color.BLACK, 110));
        g2.fillOval(cx - radius + 2, cy - radius + 5, radius * 2, radius * 2);

        //borda (a "lateral" da peça)
        g2.setColor(rim);
        g2.fillOval(cx - radius, cy - radius + 2, radius * 2, radius * 2);

        //face com brilho vindo de cima à esquerda
        g2.setPaint(new RadialGradientPaint(
            new Point2D.Float(cx - radius * 0.35f, cy - radius * 0.45f), radius * 1.4f,
            new float[] {0f, 1f},
            new Color[] {face.brighter(), face.darker()}));
        g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

        //anéis entalhados, como nas peças de madeira
        g2.setStroke(new BasicStroke(Math.max(1f, radius * 0.06f)));
        g2.setColor(Theme.alpha(rim, 170));
        int r1 = (int) (radius * 0.78);
        int r2 = (int) (radius * 0.56);
        g2.drawOval(cx - r1, cy - r1, r1 * 2, r1 * 2);
        g2.drawOval(cx - r2, cy - r2, r2 * 2, r2 * 2);

        //dama: anel dourado por fora
        if (king) {
            g2.setStroke(new BasicStroke(Math.max(2f, radius * 0.12f)));
            g2.setColor(Theme.GOLD_BRIGHT);
            int rk = (int) (radius * 0.9);
            g2.drawOval(cx - rk, cy - rk, rk * 2, rk * 2);
        }

        //símbolo do jogador
        if (symbol != null && !symbol.isEmpty()) {
            g2.setFont(Theme.serif(Font.BOLD, radius * 0.95f));
            FontMetrics fm = g2.getFontMetrics();
            int tx = cx - fm.stringWidth(symbol) / 2;
            int ty = cy - fm.getHeight() / 2 + fm.getAscent();
            g2.setColor(Theme.pieceSymbol(playerId));
            g2.drawString(symbol, tx, ty);
        }
    }

    //desenha só a letra do jogador, sem a peça redonda (usado na velha e na liga dos pontos)
    //size = altura da letra
    static void paintLetter(Graphics2D g2, int cx, int cy, float size, int playerId, String symbol) {
        if (symbol == null || symbol.isEmpty()) {return;}
        Font font = Theme.serif(Font.BOLD, size);
        TextLayout layout = new TextLayout(symbol, font, g2.getFontRenderContext());
        Rectangle2D box = layout.getBounds();
        //posição para a letra ficar bem no centro
        float x = (float) (cx - box.getWidth() / 2 - box.getX());
        float y = (float) (cy - box.getHeight() / 2 - box.getY());
        Shape letter = layout.getOutline(AffineTransform.getTranslateInstance(x, y));

        //sombra
        g2.setColor(Theme.alpha(Color.BLACK, 120));
        g2.fill(AffineTransform.getTranslateInstance(2, 3).createTransformedShape(letter));

        //contorno, para a letra aparecer tanto na casa clara quanto na escura
        g2.setStroke(new BasicStroke(Math.max(2f, size * 0.06f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.letterEdge(playerId));
        g2.draw(letter);

        //miolo da letra
        g2.setColor(Theme.letterInk(playerId));
        g2.fill(letter);
    }
}
