package ui.swing;

import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

//botão em forma de plaquinha de madeira com borda dourada
class WoodButton extends JButton {
    private boolean hover = false;
    private final boolean primary; //botão principal fica mais claro e com borda mais forte

    WoodButton(String text, boolean primary, float fontSize) {
        super(text);
        this.primary = primary;
        setFont(Theme.serif(Font.PLAIN, fontSize));
        setForeground(Theme.IVORY);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        //acende quando o mouse passa por cima
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {hover = true; repaint();}
            @Override public void mouseExited(MouseEvent e) {hover = false; repaint();}
        });
    }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + 56, fm.getHeight() + 22);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int arc = 10;
        boolean lit = hover && isEnabled();

        //sombra
        g2.setColor(Theme.alpha(java.awt.Color.BLACK, 90));
        g2.fillRoundRect(2, 4, w - 4, h - 4, arc, arc);

        //madeira
        java.awt.Color top = lit ? Theme.WOOD_LIGHT.brighter() : (primary ? Theme.WOOD_LIGHT : new java.awt.Color(0x6A4024));
        java.awt.Color bottom = lit ? Theme.WOOD_LIGHT : Theme.WOOD_DARK;
        g2.setPaint(new GradientPaint(0, 0, top, 0, h, bottom));
        g2.fillRoundRect(1, 1, w - 3, h - 5, arc, arc);

        //veios
        g2.setClip(new java.awt.geom.RoundRectangle2D.Float(1, 1, w - 3, h - 5, arc, arc));
        Backdrop.paintGrain(g2, w, h, 0, 0, 22);
        g2.setClip(null);

        //borda dourada
        g2.setStroke(new BasicStroke(primary || lit ? 1.8f : 1.2f));
        g2.setColor(lit ? Theme.GOLD_BRIGHT : Theme.GOLD);
        g2.drawRoundRect(1, 1, w - 3, h - 5, arc, arc);
        g2.setColor(Theme.alpha(Theme.GOLD_BRIGHT, 60));
        g2.drawRoundRect(4, 4, w - 9, h - 11, arc - 4, arc - 4);

        //texto centralizado
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - 4 - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(Theme.alpha(java.awt.Color.BLACK, 120));
        g2.drawString(getText(), tx, ty + 1);
        g2.setColor(isEnabled() ? (lit ? Theme.GOLD_BRIGHT : Theme.IVORY) : Theme.MUTED);
        g2.drawString(getText(), tx, ty);

        g2.dispose();
    }
}
