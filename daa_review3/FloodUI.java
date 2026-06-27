


import javax.swing.*;
import java.awt.*;

public class FloodUI {
    public static final int CELL_SIZE = 55;
    public static final int BUTTON_HEIGHT = 45;
    public static final int BUTTON_WIDTH = 110;

    public static final Font FONT_SCORE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_NORMAL = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);

    public static Color getColor(int c) {
        return switch (c) {
            case 0 -> Color.RED;
            case 1 -> Color.GREEN;
            case 2 -> Color.BLUE;
            case 3 -> Color.YELLOW;
            case 4 -> Color.ORANGE;
            case 5 -> Color.MAGENTA;
            case 6 -> Color.CYAN;
            case 7 -> Color.DARK_GRAY;
            default -> Color.BLACK;
        };
    }

    public static JButton createStyledButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setPreferredSize(new Dimension(160, 40));
        b.setBackground(Color.WHITE);
        b.setForeground(Color.DARK_GRAY);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        return b;
    }
}

