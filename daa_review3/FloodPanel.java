

import javax.swing.*;
import java.awt.*;
import java.util.LinkedList;
import java.util.Queue;

public class FloodPanel extends JPanel {
    private FloodEngine engine;

    public FloodPanel(FloodEngine engine) {
        this.engine = engine;
        updatePreferredSize();
    }

    public void updatePreferredSize() {
        // Calculate size based on current engine state
        int dim = engine.currentSize * FloodUI.CELL_SIZE;
        setPreferredSize(new Dimension(dim, dim));
        revalidate();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Enable Anti-aliasing for smoother thick lines
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = engine.currentSize;
        int cellSize = FloodUI.CELL_SIZE;

        // Center the grid in the panel
        int gridW = size * cellSize;
        int gridH = size * cellSize;
        int ox = (getWidth() - gridW) / 2;
        int oy = (getHeight() - gridH) / 2;

        // ---------------------------------------------------------
        // STEP 1: Identify which cells are currently "Flooded"
        // ---------------------------------------------------------
        boolean[][] isFlooded = new boolean[size][size];
        int floodedColorIndex = engine.board[0][0];
        
        // Simple BFS to find all connected cells of the main color
        Queue<Point> q = new LinkedList<>();
        q.add(new Point(0, 0));
        isFlooded[0][0] = true;
        
        int[][] dirs = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        
        while (!q.isEmpty()) {
            Point p = q.poll();
            for (int[] d : dirs) {
                int r = p.x + d[0];
                int c = p.y + d[1];
                if (r >= 0 && r < size && c >= 0 && c < size &&
                    !isFlooded[r][c] && engine.board[r][c] == floodedColorIndex) {
                    isFlooded[r][c] = true;
                    q.add(new Point(r, c));
                }
            }
        }

        // ---------------------------------------------------------
        // STEP 2: Draw the Cells (Fill Colors)
        // ---------------------------------------------------------
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int x = ox + j * cellSize;
                int y = oy + i * cellSize;

                // 1. Fill the color block
                g2.setColor(FloodUI.getColor(engine.board[i][j]));
                g2.fillRect(x, y, cellSize, cellSize);

                // 2. If it is NOT flooded, draw the thin grid border
                if (!isFlooded[i][j]) {
                    g2.setColor(new Color(0, 0, 0, 60)); // Light semi-transparent black
                    g2.setStroke(new BasicStroke(1));
                    g2.drawRect(x, y, cellSize, cellSize);
                }
                // If it IS flooded, we do nothing here (merging them visually)
            }
        }

        // ---------------------------------------------------------
        // STEP 3: Draw the Thick Boundary (The "Frontier" Line)
        // ---------------------------------------------------------
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // Thick Line

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                // We only care about boundaries of the flooded region
                if (isFlooded[i][j]) {
                    int x = ox + j * cellSize;
                    int y = oy + i * cellSize;

                    // Check TOP Neighbor
                    // Draw line if neighbor is out of bounds OR not flooded
                    if (i == 0 || !isFlooded[i - 1][j]) {
                        g2.drawLine(x, y, x + cellSize, y);
                    }
                    
                    // Check BOTTOM Neighbor
                    if (i == size - 1 || !isFlooded[i + 1][j]) {
                        g2.drawLine(x, y + cellSize, x + cellSize, y + cellSize);
                    }

                    // Check LEFT Neighbor
                    if (j == 0 || !isFlooded[i][j - 1]) {
                        g2.drawLine(x, y, x, y + cellSize);
                    }

                    // Check RIGHT Neighbor
                    if (j == size - 1 || !isFlooded[i][j + 1]) {
                        g2.drawLine(x + cellSize, y, x + cellSize, y + cellSize);
                    }
                }
            }
        }
    }
}