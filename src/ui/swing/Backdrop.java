package ui.swing;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.util.Random;

import javax.swing.JPanel;

//fundo das telas: madeira escura com uma luz quente no meio, como mesa iluminada por vela
class Backdrop extends JPanel {

    Backdrop() {
        setOpaque(true);
        setBackground(Theme.BG_DARK);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        //1. luz quente no centro, escurecendo para as bordas
        float radius = Math.max(w, h) * 0.75f;
        g2.setPaint(new RadialGradientPaint(
            new Point2D.Float(w * 0.5f, h * 0.42f), radius,
            new float[] {0f, 0.55f, 1f},
            new Color[] {Theme.BG_GLOW, new Color(0x22140A), Theme.BG_DARK}));
        g2.fillRect(0, 0, w, h);

        //2. veios de madeira bem fracos (linhas onduladas)
        paintGrain(g2, w, h, 0, 0, 14);

        //3. sombra no topo e embaixo (vinheta)
        g2.setPaint(new GradientPaint(0, 0, Theme.alpha(Color.BLACK, 110), 0, h * 0.18f, Theme.alpha(Color.BLACK, 0)));
        g2.fillRect(0, 0, w, (int) (h * 0.18f));
        g2.setPaint(new GradientPaint(0, h * 0.82f, Theme.alpha(Color.BLACK, 0), 0, h, Theme.alpha(Color.BLACK, 140)));
        g2.fillRect(0, (int) (h * 0.82f), w, h);

        g2.dispose();
    }

    //desenha veios de madeira dentro do retângulo (x, y, w, h)
    //a semente fixa faz o desenho ser sempre igual (não "pisca" ao redesenhar)
    static void paintGrain(Graphics2D g2, int w, int h, int x, int y, int alpha) {
        Random random = new Random(42);
        g2.setColor(Theme.alpha(Color.BLACK, alpha));
        for (int line = 0; line < h; line += 5 + random.nextInt(7)) {
            double phase = random.nextDouble() * Math.PI * 2;
            double amplitude = 1 + random.nextDouble() * 3;
            int prevX = x;
            int prevY = y + line;
            for (int px = 8; px <= w; px += 8) {
                int py = y + line + (int) (Math.sin(px / 90.0 + phase) * amplitude);
                g2.drawLine(prevX, prevY, x + px, py);
                prevX = x + px;
                prevY = py;
            }
        }
    }
}
