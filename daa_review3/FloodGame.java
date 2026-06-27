

import javax.swing.*;
import javax.swing.border.EtchedBorder;
import java.awt.*;
import java.awt.event.*;

public class FloodGame extends JFrame implements ActionListener {

    private final int CPU_DEPTH = 3; 
    
    FloodEngine engine = new FloodEngine();
    FloodPanel gamePanel;

    JLabel playerLabel, cpuLabel;
    JPanel rightPanel = new JPanel();
    JPanel leftPanel = new JPanel();

    JButton modeButton, colorButton, refreshButton, undoButton, hintButton; 
    boolean playerTurn = true;

    public FloodGame() {
        setTitle("Flood Game - Undo Edition");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        playerLabel = new JLabel("Player: 0");
        playerLabel.setFont(FloodUI.FONT_SCORE);
        playerLabel.setForeground(new Color(0, 0, 150));

        cpuLabel = new JLabel("CPU: 0");
        cpuLabel.setFont(FloodUI.FONT_SCORE);
        cpuLabel.setForeground(new Color(150, 0, 0));
        cpuLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        engine.initBoard(9, 6);
        gamePanel = new FloodPanel(engine);

        JPanel topPanel = new JPanel(new GridLayout(1, 2));
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(EtchedBorder.RAISED),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        topPanel.setBackground(SystemColor.control);
        topPanel.add(playerLabel);
        topPanel.add(cpuLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerContainer = new JPanel(new GridBagLayout());
        GridBagConstraints wc = new GridBagConstraints();

        setupLeftPanel();
        setupRightPanel();

        wc.gridx = 0; wc.gridy = 0;
        wc.weightx = 0; wc.weighty = 1;
        wc.anchor = GridBagConstraints.NORTHWEST;
        wc.insets = new Insets(40, 30, 0, 100);
        centerContainer.add(leftPanel, wc);

        wc.gridx = 1;
        wc.anchor = GridBagConstraints.CENTER;
        wc.insets = new Insets(20, 0, 20, 0);
        centerContainer.add(gamePanel, wc);

        wc.gridx = 2;
        wc.weighty = 1;
        wc.anchor = GridBagConstraints.CENTER;
        wc.insets = new Insets(0, 100, 0, 30);
        centerContainer.add(rightPanel, wc);

        add(centerContainer, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    void setupLeftPanel() {
        leftPanel.removeAll();
        leftPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 15, 0); 
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPopupMenu modeMenu = new JPopupMenu();
        addMenuItem(modeMenu, "Easy (6x6)", () -> setMode("Easy", 6));
        addMenuItem(modeMenu, "Medium (9x9)", () -> setMode("Medium", 9));
        addMenuItem(modeMenu, "Hard (12x12)", () -> setMode("Hard", 12));
        modeButton = FloodUI.createStyledButton("Mode: Medium \u25BC");
        modeButton.addActionListener(e -> modeMenu.show(modeButton, 0, modeButton.getHeight()));
        leftPanel.add(modeButton, gbc);

        gbc.gridy++;
        JPopupMenu colorMenu = new JPopupMenu();
        addMenuItem(colorMenu, "4 Colors", () -> setColors("4", 4));
        addMenuItem(colorMenu, "6 Colors", () -> setColors("6", 6));
        addMenuItem(colorMenu, "8 Colors", () -> setColors("8", 8));
        colorButton = FloodUI.createStyledButton("Colors: 6 \u25BC");
        colorButton.addActionListener(e -> colorMenu.show(colorButton, 0, colorButton.getHeight()));
        leftPanel.add(colorButton, gbc);

        gbc.gridy++;
        hintButton = FloodUI.createStyledButton("Hint \uD83D\uDCA1");
        hintButton.addActionListener(e -> showMaxColorHint());
        leftPanel.add(hintButton, gbc);

        gbc.gridy++;
        undoButton = FloodUI.createStyledButton("Undo \u21A9");
        undoButton.addActionListener(e -> performUndo());
        leftPanel.add(undoButton, gbc);

        leftPanel.revalidate();
        leftPanel.repaint();
    }

    void showMaxColorHint() {
        int hintColor = engine.getHintColor();
        if (hintColor == -1) {
            JOptionPane.showMessageDialog(this, "No useful hint available!");
            return;
        }
        JOptionPane.showMessageDialog(this,
            "Try this color:", "Hint \uD83D\uDCA1",
            JOptionPane.INFORMATION_MESSAGE,
            new ColorIcon(FloodUI.getColor(hintColor), 30)
        );
    }

    void performUndo() {
        if (!playerTurn) return; 
        
        boolean success = engine.undoLastMove();
        if (success) {
            updateStats();
            gamePanel.repaint(); 
        } else {
            JOptionPane.showMessageDialog(this, "No more moves to undo!");
        }
    }

    void setupRightPanel() {
        rightPanel.removeAll();
        int total = engine.currentColorCount + 1;
        rightPanel.setLayout(new GridLayout(total, 1, 0, 15));

        for (int i = 0; i < engine.currentColorCount; i++) {
            CircleButton b = new CircleButton(FloodUI.getColor(i));
            b.setPreferredSize(new Dimension(FloodUI.BUTTON_WIDTH, FloodUI.BUTTON_HEIGHT));
            b.setActionCommand(String.valueOf(i));
            b.addActionListener(this);
            rightPanel.add(b);
        }

        refreshButton = new JButton("New Game");
        refreshButton.setFont(FloodUI.FONT_BOLD);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createBevelBorder(0));
        refreshButton.addActionListener(e -> resetGame());
        rightPanel.add(refreshButton);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    void addMenuItem(JPopupMenu menu, String text, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(FloodUI.FONT_NORMAL);
        item.addActionListener(e -> action.run());
        menu.add(item);
    }

    void setMode(String label, int size) {
        modeButton.setText("Mode: " + label + " \u25BC");
        engine.initBoard(size, engine.currentColorCount);
        resetGameState();
    }

    void setColors(String label, int count) {
        colorButton.setText("Colors: " + label + " \u25BC");
        engine.initBoard(engine.currentSize, count);
        resetGameState();
    }

    void resetGame() {
        engine.initBoard(engine.currentSize, engine.currentColorCount);
        resetGameState();
    }

    void resetGameState() {
        playerTurn = true;
        updateStats();
        setupRightPanel();
        gamePanel.updatePreferredSize();
        pack();
        setLocationRelativeTo(null);
        gamePanel.repaint();
    }

    void updateStats() {
        playerLabel.setText("Player: " + engine.playerScore);
        cpuLabel.setText("CPU: " + engine.cpuScore);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!playerTurn) return;

        engine.saveGameSnapshot();

        int color = Integer.parseInt(e.getActionCommand());
        engine.floodFillApply(color);
        engine.updateScore(true);
        updateStats();
        gamePanel.repaint();

        if (engine.isGameEnded()) {
            showResultDialog();
            return;
        }

        playerTurn = false;
        Timer cpuTimer = new Timer(1200, ev -> { 
            
            int cpuColor = engine.getBestColorTrueBacktracking(CPU_DEPTH); 
            
            engine.floodFillApply(cpuColor);
            engine.updateScore(false);
            updateStats();
            gamePanel.repaint();

            if (engine.isGameEnded()) {
                showResultDialog();
                return;
            }
            playerTurn = true;
        });
        cpuTimer.setRepeats(false);
        cpuTimer.start();
    }

    void showResultDialog() {
        JDialog dialog = new JDialog(this, "Game Over", true);
        dialog.setUndecorated(true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        content.setBackground(new Color(245, 245, 245));

        String titleText = "⚖️ IT'S A TIE!";
        Color titleColor = Color.DARK_GRAY;
        if (engine.playerScore > engine.cpuScore) {
            titleText = "🎉 YOU WON! 🎉"; titleColor = new Color(0, 150, 0);
        } else if (engine.cpuScore > engine.playerScore) {
            titleText = "🤖 CPU WON!"; titleColor = new Color(180, 0, 0);
        }

        JLabel title = new JLabel(titleText);
        title.setFont(FloodUI.FONT_TITLE);
        title.setForeground(titleColor);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel scores = new JLabel("Player: " + engine.playerScore + "  vs  CPU: " + engine.cpuScore);
        scores.setFont(FloodUI.FONT_NORMAL);
        scores.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton okButton = new JButton("Play Again");
        okButton.setFont(FloodUI.FONT_BOLD);
        okButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        okButton.addActionListener(ev -> { dialog.dispose(); resetGame(); });

        content.add(Box.createVerticalStrut(30));
        content.add(title);
        content.add(Box.createVerticalStrut(20));
        content.add(scores);
        content.add(Box.createVerticalStrut(40));
        content.add(okButton);
        dialog.add(content);
        dialog.setVisible(true);
    }

    class ColorIcon implements Icon {
        private final Color color;
        private final int size;
        ColorIcon(Color c, int s) { color = c; size = s; }
        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(color);
            g.fillOval(x, y, size, size);
            g.setColor(Color.BLACK);
            g.drawOval(x, y, size, size);
        }
    }
    
    class CircleButton extends JButton {
        public CircleButton(Color c) {
            setBackground(c);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int diameter = Math.min(getWidth(), getHeight()) - 4;
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;
            
            g2.setColor(new Color(0,0,0,50));
            g2.fillOval(x+2, y+2, diameter, diameter);
            g2.setColor(getBackground());
            g2.fillOval(x, y, diameter, diameter);
            g2.setColor(Color.DARK_GRAY);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(x, y, diameter, diameter);
            g2.setColor(new Color(255, 255, 255, 100));
            g2.fillOval(x + diameter/4, y + diameter/4, diameter/3, diameter/3);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FloodGame::new);
    }
}