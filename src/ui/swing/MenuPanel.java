package ui.swing;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.util.function.IntConsumer;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

//tela inicial: título, um botão por jogo encontrado na pasta games/ e o botão de sair
class MenuPanel extends Backdrop {

    //titles = nomes dos arquivos; notice = mensagem de erro para mostrar (ou null)
    //onChoice recebe o número escolhido: 1, 2, 3... ou 0 para sair
    MenuPanel(String[] titles, String notice, IntConsumer onChoice) {
        setLayout(new GridBagLayout()); //GridBagLayout sem regras = centraliza a coluna no meio da tela

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        column.add(centered(new Ornament()));
        column.add(Box.createVerticalStrut(14));
        column.add(centered(label("BOARD GAME ENGINE", Theme.title(42f), Theme.GOLD_BRIGHT)));
        column.add(Box.createVerticalStrut(6));
        column.add(centered(label("Escolha o seu jogo", Theme.serif(Font.ITALIC, 19f), Theme.MUTED)));
        column.add(Box.createVerticalStrut(30));

        //um botão por jogo, todos com a mesma largura
        int buttonWidth = 360;
        for (int i = 0; i < titles.length; i++) {
            int number = i + 1;
            WoodButton button = new WoodButton(Theme.prettyTitle(titles[i]), true, 21f);
            button.addActionListener(e -> onChoice.accept(number));
            fixWidth(button, buttonWidth);
            column.add(centered(button));
            column.add(Box.createVerticalStrut(12));
        }

        column.add(Box.createVerticalStrut(14));
        WoodButton exit = new WoodButton("Sair", false, 16f);
        exit.addActionListener(e -> onChoice.accept(0));
        fixWidth(exit, 160);
        column.add(centered(exit));

        //mensagem de erro (ex: JSON inválido), aparece embaixo dos botões
        if (notice != null && !notice.isBlank()) {
            column.add(Box.createVerticalStrut(22));
            Font font = Theme.serif(Font.PLAIN, 15f);
            JLabel msg = label(html(notice, font, 460, true), font, Theme.ERROR);
            msg.setHorizontalAlignment(SwingConstants.CENTER);
            column.add(centered(msg));
        }

        column.add(Box.createVerticalStrut(18));
        column.add(centered(new Ornament()));

        add(column);
    }

    private static JLabel label(String text, Font font, java.awt.Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private static Component centered(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    private static void fixWidth(JComponent c, int width) {
        Dimension d = new Dimension(width, c.getPreferredSize().height);
        c.setPreferredSize(d);
        c.setMaximumSize(d);
        c.setMinimumSize(d);
    }

    //quebra o texto em linhas que cabem na largura (em pixels) e monta um JLabel em HTML
    //center = centralizar as linhas (menu) ou deixar à esquerda (painel da partida)
    static String html(String text, Font font, int width, boolean center) {
        FontMetrics fm = new JLabel().getFontMetrics(font);
        StringBuilder out = new StringBuilder("<html>").append(center ? "<center>" : "");
        String[] paragraphs = text.trim().split("\n", -1);
        for (int p = 0; p < paragraphs.length; p++) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraphs[p].split(" ")) {
                String attempt = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(attempt) > width && line.length() > 0) {
                    out.append(escape(line.toString())).append("<br>");
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(attempt);
                }
            }
            out.append(escape(line.toString()));
            if (p < paragraphs.length - 1) {out.append("<br>");}
        }
        return out.append(center ? "</center>" : "").append("</html>").toString();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    //enfeite dourado: ——— ◆ ———
    static class Ornament extends JComponent {
        Ornament() {
            setPreferredSize(new Dimension(320, 16));
            setMaximumSize(new Dimension(320, 16));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int cy = getHeight() / 2;
            int cx = w / 2;
            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(Theme.GOLD);
            g2.drawLine(20, cy, cx - 16, cy);
            g2.drawLine(cx + 16, cy, w - 20, cy);
            int[] xs = {cx, cx + 7, cx, cx - 7};
            int[] ys = {cy - 7, cy, cy + 7, cy};
            g2.fillPolygon(xs, ys, 4);
            g2.fillOval(cx - 24, cy - 2, 4, 4);
            g2.fillOval(cx + 20, cy - 2, 4, 4);
            g2.dispose();
        }
    }
}
