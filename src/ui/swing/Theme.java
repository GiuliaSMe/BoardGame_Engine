package ui.swing;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.font.TextAttribute;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

//cores e fontes da janela, num lugar só
//estética: madeira escura, marfim e dourado, como um tabuleiro antigo à luz de vela
final class Theme {

    private Theme() {}

    //----- fundo -----
    static final Color BG_DARK  = new Color(0x120A05); //quase preto, cantos da tela
    static final Color BG_GLOW  = new Color(0x3E2716); //luz "de vela" no centro

    //----- madeira -----
    static final Color WOOD_LIGHT = new Color(0x8A5A33);
    static final Color WOOD_DARK  = new Color(0x4A2A16);
    static final Color WOOD_DEEP  = new Color(0x2A170C);

    //----- casas do tabuleiro -----
    static final Color SQUARE_LIGHT = new Color(0xE6D2AA); //marfim
    static final Color SQUARE_DARK  = new Color(0x5A3520); //nogueira
    static final Color FELT         = new Color(0x3A2416); //fundo do tabuleiro de paredes

    //----- detalhes -----
    static final Color GOLD        = new Color(0xC9A45C);
    static final Color GOLD_BRIGHT = new Color(0xE9CF92);
    static final Color IVORY       = new Color(0xF3E6CC);
    static final Color MUTED       = new Color(0xB39570);
    static final Color ERROR       = new Color(0xE79A6B);

    //cores das peças de cada jogador: {face, borda, letra}
    //jogador 1 = marfim, jogador 2 = café, jogador 3 = mármore preto, jogador 4 = latão
    private static final Color[][] PLAYER_COLORS = {
        {new Color(0xEFE0C2), new Color(0xB8976B), new Color(0x3A2414)},
        {new Color(0x3F2517), new Color(0x1C100A), new Color(0xF0E2C4)},
        {new Color(0x1E1E21), new Color(0x5C5C60), new Color(0xE8E2D6)},
        {new Color(0xB8893B), new Color(0x6E501F), new Color(0x22160A)},
    };

    static Color pieceFace(int playerId)   {return PLAYER_COLORS[playerId % PLAYER_COLORS.length][0];}
    static Color pieceRim(int playerId)    {return PLAYER_COLORS[playerId % PLAYER_COLORS.length][1];}
    static Color pieceSymbol(int playerId) {return PLAYER_COLORS[playerId % PLAYER_COLORS.length][2];}

    //cores das letras soltas (velha e liga dos pontos): {miolo, contorno}
    //jogador 1 = marfim, jogador 2 = café escuro com borda dourada, jogador 3 = vinho, jogador 4 = latão
    private static final Color[][] LETTER_COLORS = {
        {new Color(0xF6EBD3), new Color(0x2A170C)},
        {new Color(0x24140B), new Color(0xD9B872)},
        {new Color(0x8E2A22), new Color(0xF3E6CC)},
        {new Color(0xD6A84E), new Color(0x2A170C)},
    };

    static Color letterInk(int playerId)  {return LETTER_COLORS[playerId % LETTER_COLORS.length][0];}
    static Color letterEdge(int playerId) {return LETTER_COLORS[playerId % LETTER_COLORS.length][1];}

    //----- fontes -----
    //usa a primeira fonte "clássica" que existir no computador
    private static final String SERIF_FAMILY = pickFamily("Georgia", "Palatino Linotype", "Book Antiqua", "Garamond", "Serif");

    static Font serif(int style, float size) {
        return new Font(SERIF_FAMILY, style, 1).deriveFont(size);
    }

    //fonte de título com as letras mais espaçadas
    static Font title(float size) {
        return serif(Font.BOLD, size).deriveFont(Map.of(TextAttribute.TRACKING, 0.12f));
    }

    private static String pickFamily(String... wanted) {
        Set<String> installed = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String name : wanted) {
            if (installed.contains(name)) {return name;}
        }
        return Font.SERIF;
    }

    //cor com transparência (alpha de 0 a 255)
    static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    //"jogo_da_velha" -> "Jogo da Velha"
    static String prettyTitle(String fileName) {
        Set<String> small = Set.of("da", "de", "do", "das", "dos", "e");
        String[] words = fileName.replace('_', ' ').trim().split("\\s+");
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String w = words[i].toLowerCase();
            if (w.isEmpty()) {continue;}
            if (i > 0 && small.contains(w)) {out.append(w);}
            else {out.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));}
            if (i < words.length - 1) {out.append(' ');}
        }
        return out.toString();
    }
}
