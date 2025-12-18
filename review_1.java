package endsem;
import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;


public class FloodGame_R1 extends JFrame implements ActionListener {

    static final int SIZE = 10;//size
    static final int CELL_SIZE = 40;
    static final int COLOR_COUNT = 6;//total colours

    int[][] board = new int[SIZE][SIZE];//cre 2d array eff,esy comp
    Random rand = new Random();//ran num
    boolean playerTurn = true;//ndicates whose turn it is  ,,,prevent human while cpu

    JPanel buttonPanel = new JPanel(new GridLayout(1, COLOR_COUNT));//for sel color 1 row 6 colo

    public FloodGame_R1() {
        setTitle("Flood Game - Review 1 (Greedy CPU)");
        setSize(550, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

     initBoard();

        // Color buttons
        for (int i = 0; i < COLOR_COUNT; i++) {
            JButton b = new JButton();//allo user to chose color
            b.setBackground(getColor(i));
            b.setActionCommand(String.valueOf(i));
            b.addActionListener(this);
            buttonPanel.add(b);
        }
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // Initialize board with random colors
    void initBoard() {
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                board[i][j] = rand.nextInt(COLOR_COUNT);
  }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        drawBoard(g);
    }

    void drawBoard(Graphics g) {
        int offsetX = 50, offsetY = 50;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                g.setColor(getColor(board[i][j]));
                g.fillRect(offsetX + j * CELL_SIZE, offsetY + i * CELL_SIZE,
                        CELL_SIZE, CELL_SIZE);
                g.setColor(Color.BLACK);
                g.drawRect(offsetX + j * CELL_SIZE, offsetY + i * CELL_SIZE,
                        CELL_SIZE, CELL_SIZE);
            }
        }
    }

    Color getColor(int c) {
        return switch (c) {
            case 0 -> Color.RED;
            case 1 -> Color.GREEN;
            case 2 -> Color.BLUE;
            case 3 -> Color.YELLOW;
            case 4 -> Color.ORANGE;
            default -> Color.MAGENTA;
        };
    }

    // ---------- BFS Flood Fill (Graph Representation) ----------

    // Actually apply flood on the real board
    void floodFillApply(int newColor) {
        int original = board[0][0];
        if (newColor == original) return;

        boolean[][] visited = new boolean[SIZE][SIZE];
        Queue<Point> q = new LinkedList<>();

        q.add(new Point(0, 0));
        visited[0][0] = true;

        while (!q.isEmpty()) {
            Point p = q.poll();
            board[p.x][p.y] = newColor;

            for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                int nx = p.x + d[0], ny = p.y + d[1];
                if (nx >= 0 && nx < SIZE && ny >= 0 && ny < SIZE &&
                        !visited[nx][ny] && board[nx][ny] == original) {
                    visited[nx][ny] = true;
                    q.add(new Point(nx, ny));
                }
            }
        }
        repaint();
    }

    // Simulate flood on a TEMP board and return how many cells we get
    int simulateFloodGain(int[][] tempBoard, int newColor) {
        int original = tempBoard[0][0];
        if (newColor == original) return 0;

        boolean[][] visited = new boolean[SIZE][SIZE];
        Queue<Point> q = new LinkedList<>();
        List<Point> region = new ArrayList<>();

        // find current region
        q.add(new Point(0, 0));
        visited[0][0] = true;

        while (!q.isEmpty()) {
            Point p = q.poll();
            region.add(p);
            for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                int nx = p.x + d[0], ny = p.y + d[1];
                if (nx >= 0 && nx < SIZE && ny >= 0 && ny < SIZE &&
                        !visited[nx][ny] && tempBoard[nx][ny] == original) {
                    visited[nx][ny] = true;
                    q.add(new Point(nx, ny));
                }
            }
        }

        // change region color
        for (Point p : region) {
            tempBoard[p.x][p.y] = newColor;
        }

        // count new region size after flood
        boolean[][] visited2 = new boolean[SIZE][SIZE];
        Queue<Point> q2 = new LinkedList<>();
        q2.add(new Point(0, 0));
        visited2[0][0] = true;
        int count = 0;

        while (!q2.isEmpty()) {
            Point p = q2.poll();
            count++;
            for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                int nx = p.x + d[0], ny = p.y + d[1];
                if (nx >= 0 && nx < SIZE && ny >= 0 && ny < SIZE &&
                        !visited2[nx][ny] && tempBoard[nx][ny] == newColor) {
                    visited2[nx][ny] = true;
                    q2.add(new Point(nx, ny));
                }
            }
        }

        return count; // bigger = better move
    }

    int[][] copyBoard(int[][] src) {
        int[][] dest = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++)
            System.arraycopy(src[i], 0, dest[i], 0, SIZE);
        return dest;
    }

    // ---------- Greedy CPU Logic for Review-1 ----------

    int chooseGreedyColor() {
        int currentColor = board[0][0];
        int bestColor = currentColor;
        int bestGain = -1;

        for (int c = 0; c < COLOR_COUNT; c++) {
            if (c == currentColor) continue; // no gain if same color

            int[][] temp = copyBoard(board);
            int gain = simulateFloodGain(temp, c);

            if (gain > bestGain) {
                bestGain = gain;
                bestColor = c;
            }
        }

        // fallback: if all gains are bad, pick random different color
        if (bestGain <= 0) {
            int c;
            do {
                c = rand.nextInt(COLOR_COUNT);
            } while (c == currentColor);
            bestColor = c;
        }

        return bestColor;
    }

   
    public void actionPerformed(ActionEvent e) {
        int color = Integer.parseInt(e.getActionCommand());
        if (playerTurn) {
            floodFillApply(color);

            if (isGameWon()) {
                JOptionPane.showMessageDialog(this, 
                    "🎉 Player Wins! You flooded the board!");
                System.exit(0);
            }

            playerTurn = false;

            // CPU move after small delay using GREEDY
            Timer timer = new Timer(600, cpu -> {
                int cpuColor = chooseGreedyColor();
                floodFillApply(cpuColor);

                if (isGameWon()) {
                    JOptionPane.showMessageDialog(this,
                        "🤖 CPU Wins! Better luck next time!");
                    System.exit(0);
                }

                playerTurn = true;
            });
            timer.setRepeats(false);
            timer.start();
        }
        
        
    }
    

    private boolean isGameWon() {
    	 int color = board[0][0];
    	    for (int i = 0; i < SIZE; i++) {
    	        for (int j = 0; j < SIZE; j++) {
    	            if (board[i][j] != color) return false;
    	        }
    	    }
    	    return true;
    	
	
	}

	public static void main(String[] args) {
        SwingUtilities.invokeLater(FloodGame_R1::new);
    }
}
