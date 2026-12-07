package ui.swing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

//tela da partida: tabuleiro à esquerda e, à direita, um painel com a vez, o placar e o formulário da jogada
class GamePanel extends Backdrop {

    private static final int SIDE_WIDTH = 300;

    final BoardView board = new BoardView();

    private final JLabel turnLabel = text("", Theme.serif(Font.BOLD, 20f), Theme.IVORY);
    private final PieceChip turnChip = new PieceChip(34);
    private boolean lettersOnly = false; //true = jogadores aparecem só como letra (velha e liga)
    private final JPanel playersBox = column();
    private final JPanel formBox = column();
    private final JLabel status = text(" ", Theme.serif(Font.PLAIN, 14f), Theme.ERROR);

    private final List<String> questions = new ArrayList<>();
    private final List<JTextField> fields = new ArrayList<>();
    private Consumer<List<String>> onSubmit;

    //botão de sair no meio da partida (pede confirmação com um segundo clique)
    private final WoodButton quitButton = new WoodButton("Voltar ao menu", false, 14f);
    private final JPanel quitRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private boolean quitArmed = false; //true = já clicou uma vez, falta confirmar

    //onQuit = o que fazer quando o jogador confirmar que quer sair da partida
    GamePanel(String gameTitle, Runnable onQuit) {
        setLayout(new BorderLayout(24, 0));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        add(board, BorderLayout.CENTER);

        //----- painel lateral -----
        JPanel side = new Card();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        side.setPreferredSize(new Dimension(SIDE_WIDTH, 10));

        side.add(left(text(wrap(gameTitle, Theme.serif(Font.BOLD, 24f)), Theme.serif(Font.BOLD, 24f), Theme.GOLD_BRIGHT)));
        side.add(Box.createVerticalStrut(10));
        side.add(left(new MenuPanel.Ornament()));
        side.add(Box.createVerticalStrut(18));

        side.add(left(text("VEZ DE", Theme.serif(Font.BOLD, 12f), Theme.MUTED)));
        side.add(Box.createVerticalStrut(6));
        JPanel turnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        turnRow.setOpaque(false);
        turnRow.add(turnChip);
        turnRow.add(turnLabel);
        side.add(left(compact(turnRow)));
        side.add(Box.createVerticalStrut(20));

        side.add(left(text("JOGADORES", Theme.serif(Font.BOLD, 12f), Theme.MUTED)));
        side.add(Box.createVerticalStrut(6));
        side.add(left(playersBox));
        side.add(Box.createVerticalStrut(20));

        side.add(left(formBox));
        side.add(Box.createVerticalStrut(12));
        side.add(left(status));
        side.add(Box.createVerticalGlue());

        //sair no meio da partida: 1º clique pede confirmação, 2º clique sai
        quitRow.setOpaque(false);
        quitRow.add(quitButton);
        quitButton.addActionListener(e -> {
            if (!quitArmed) {
                quitArmed = true;
                quitButton.setText("Sair da partida? Clique de novo");
                quitRow.revalidate();
                return;
            }
            disarmQuit();
            onSubmit = null;
            board.setClickable(false);
            onQuit.run();
        });
        side.add(left(compact(quitRow)));

        add(side, BorderLayout.EAST);

        board.setClickListener(this::fillFromClick);
    }

    //----- placar -----

    //symbols e points na ordem dos jogadores; showPoints = mostrar os pontos ao lado
    void setPlayers(String[] symbols, int[] points, boolean showPoints) {
        playersBox.removeAll();
        for (int i = 0; i < symbols.length; i++) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
            row.setOpaque(false);
            PieceChip chip = new PieceChip(24);
            chip.set(i, symbols[i]);
            row.add(chip);
            String label = "Jogador " + (i + 1);
            if (showPoints) {label += "   —   " + points[i] + (points[i] == 1 ? " ponto" : " pontos");}
            row.add(text(label, Theme.serif(Font.PLAIN, 16f), Theme.IVORY));
            playersBox.add(left(compact(row)));
        }
        playersBox.revalidate();
        playersBox.repaint();
    }

    //troca o jeito de desenhar os jogadores: só a letra (true) ou peça redonda (false)
    void setLettersOnly(boolean lettersOnly) {
        this.lettersOnly = lettersOnly;
        board.setLettersOnly(lettersOnly);
        repaint();
    }

    void setTurn(int playerId, String symbol) {
        turnChip.set(playerId, symbol);
        turnLabel.setText("Jogador " + (playerId + 1));
    }

    //----- formulário da jogada -----

    //monta um campo para cada pergunta da regra (ex: "Linha", "Coluna")
    //a tela não sabe o que as perguntas significam: só repete o que a regra pediu
    void askMove(List<String> newQuestions, Consumer<List<String>> onSubmit) {
        this.onSubmit = onSubmit;
        questions.clear();
        questions.addAll(newQuestions);
        fields.clear();
        formBox.removeAll();

        formBox.add(left(text("SUA JOGADA", Theme.serif(Font.BOLD, 12f), Theme.MUTED)));
        formBox.add(Box.createVerticalStrut(4));
        formBox.add(left(text("Clique no tabuleiro ou digite abaixo", Theme.serif(Font.ITALIC, 13f), Theme.MUTED)));
        formBox.add(Box.createVerticalStrut(10));

        for (String q : newQuestions) {
            formBox.add(left(text(wrap(q, Theme.serif(Font.PLAIN, 14f)), Theme.serif(Font.PLAIN, 14f), Theme.IVORY)));
            formBox.add(Box.createVerticalStrut(3));
            JTextField field = styledField();
            field.addActionListener(e -> submit()); //Enter também joga
            fields.add(field);
            formBox.add(left(field));
            formBox.add(Box.createVerticalStrut(8));
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        WoodButton play = new WoodButton("Jogar", true, 16f);
        play.addActionListener(e -> submit());
        WoodButton clear = new WoodButton("Limpar", false, 14f);
        clear.addActionListener(e -> clearFields());
        buttons.add(play);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(clear);
        formBox.add(Box.createVerticalStrut(4));
        formBox.add(left(compact(buttons)));

        board.clearSelected();
        board.setClickable(true);
        formBox.revalidate();
        formBox.repaint();
        if (!fields.isEmpty()) {fields.get(0).requestFocusInWindow();}
    }

    //clique no tabuleiro: preenche o próximo campo vazio de "Linha", de "Coluna" e de "Lado"
    //quando tudo estiver preenchido, joga sozinho
    private void fillFromClick(int row, int column, Character side) {
        if (onSubmit == null) {return;}
        boolean rowDone = false, columnDone = false, sideDone = false;
        for (int i = 0; i < fields.size(); i++) {
            JTextField field = fields.get(i);
            if (!field.getText().isBlank()) {continue;}
            String q = questions.get(i).toLowerCase();
            if (!rowDone && q.startsWith("linha")) {field.setText(String.valueOf(row)); rowDone = true;}
            else if (!columnDone && q.startsWith("coluna")) {field.setText(String.valueOf(column)); columnDone = true;}
            else if (!sideDone && side != null && q.startsWith("lado")) {field.setText(String.valueOf(side)); sideDone = true;}
        }
        if (!rowDone && !columnDone && !sideDone) {return;} //o clique não preencheu nada

        board.addSelected(row, column);
        boolean allFilled = fields.stream().noneMatch(f -> f.getText().isBlank());
        if (allFilled) {submit();}
    }

    private void submit() {
        if (onSubmit == null) {return;}
        List<String> answers = new ArrayList<>();
        for (JTextField f : fields) {answers.add(f.getText().trim());}
        Consumer<List<String>> callback = onSubmit;
        onSubmit = null; //só aceita uma resposta por pergunta
        board.setClickable(false);
        disarmQuit();
        setStatus(" ");
        callback.accept(answers);
    }

    private void clearFields() {
        for (JTextField f : fields) {f.setText("");}
        board.clearSelected();
    }

    //desfaz o "clique de novo para sair" (ex: o jogador mudou de ideia e jogou)
    private void disarmQuit() {
        quitArmed = false;
        quitButton.setText("Voltar ao menu");
        quitRow.revalidate();
    }

    void setStatus(String message) {
        status.setText(message == null || message.isBlank() ? " " : wrap(message, status.getFont()));
    }

    //texto que quebra linha sozinho na largura do painel
    private static String wrap(String text, Font font) {
        return MenuPanel.html(text, font, SIDE_WIDTH - 64, false);
    }

    //fim de jogo: troca o formulário pelo botão de voltar ao menu
    void showEnd(String result, Runnable onBack) {
        board.setResult(result);
        board.setClickable(false);
        board.clearSelected();
        onSubmit = null;
        quitRow.setVisible(false); //no fim de jogo já existe o botão de voltar
        formBox.removeAll();
        formBox.add(left(text("FIM DE JOGO", Theme.serif(Font.BOLD, 12f), Theme.MUTED)));
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(left(text(wrap(result, Theme.serif(Font.BOLD, 20f)), Theme.serif(Font.BOLD, 20f), Theme.GOLD_BRIGHT)));
        formBox.add(Box.createVerticalStrut(16));
        WoodButton back = new WoodButton("Voltar ao menu", true, 16f);
        back.addActionListener(e -> onBack.run());
        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        backRow.setOpaque(false);
        backRow.add(back);
        formBox.add(left(compact(backRow)));
        formBox.revalidate();
        formBox.repaint();
    }

    //----- peças pequenas de componentes -----

    private static JLabel text(String s, Font font, Color color) {
        JLabel l = new JLabel(s);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    //alinha à esquerda; textos ganham a largura toda do painel para não serem cortados
    private static Component left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (c instanceof JLabel) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        }
        return c;
    }

    //impede que uma linha (FlowLayout) estique para baixo e deixe buracos entre os itens
    private static JPanel compact(JPanel row) {
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private static JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(Theme.serif(Font.PLAIN, 16f));
        f.setForeground(Theme.IVORY);
        f.setBackground(new Color(0x24150C));
        f.setCaretColor(Theme.GOLD_BRIGHT);
        f.setSelectionColor(Theme.alpha(Theme.GOLD, 120));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.alpha(Theme.GOLD, 150), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        Dimension d = new Dimension(SIDE_WIDTH - 44, 34);
        f.setPreferredSize(d);
        f.setMaximumSize(d);
        return f;
    }

    //cartão escuro e translúcido com borda dourada, onde fica o painel lateral
    private static class Card extends JPanel {
        Card() {setOpaque(false);}

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.alpha(Color.BLACK, 120));
            g2.fillRoundRect(4, 8, getWidth() - 6, getHeight() - 10, 18, 18);
            g2.setColor(Theme.alpha(new Color(0x1A0F08), 215));
            g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 6, 18, 18);
            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(Theme.alpha(Theme.GOLD, 160));
            g2.drawRoundRect(0, 0, getWidth() - 5, getHeight() - 7, 18, 18);
            g2.dispose();
        }
    }

    //peça pequena usada no painel (vez e lista de jogadores)
    private class PieceChip extends JComponent {
        private int playerId = 0;
        private String symbol = "";

        PieceChip(int size) {
            Dimension d = new Dimension(size + 6, size + 8);
            setPreferredSize(d);
            setMinimumSize(d);
        }

        void set(int playerId, String symbol) {
            this.playerId = playerId;
            this.symbol = symbol;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int radius = (Math.min(getWidth(), getHeight()) - 8) / 2;
            if (lettersOnly) {
                PiecePainter.paintLetter(g2, getWidth() / 2, getHeight() / 2 - 2, radius * 1.6f, playerId, symbol);
            } else {
                PiecePainter.paint(g2, getWidth() / 2, getHeight() / 2 - 2, radius, playerId, symbol, false);
            }
            g2.dispose();
        }
    }
}
