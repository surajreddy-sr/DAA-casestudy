

import java.awt.Point;
import java.util.*;

// GameState stores a deep copy of the board for undo
class GameState {
    int[][] board;
    int playerScore;
    int cpuScore;
    int previousAreaSize;

    GameState(int[][] b, int ps, int cs, int pas) {
        int size = b.length;
        board = new int[size][size];
        for(int i=0; i<size; i++) {
            System.arraycopy(b[i], 0, board[i], 0, size);
        }
        playerScore = ps;
        cpuScore = cs;
        previousAreaSize = pas;
    }
}

public class FloodEngine {
    public int[][] board;
    public int currentSize;
    public int currentColorCount;
    public int playerScore = 0;
    public int cpuScore = 0;
    private int previousAreaSize = 0;
    private final Random rand = new Random();
    
    // Stack to store history for Undo functionality
    private final Stack<GameState> history = new Stack<>();

    public void initBoard(int size, int colors) {
        this.currentSize = size;
        this.currentColorCount = colors;
        board = new int[currentSize][currentSize];
        for (int i = 0; i < currentSize; i++)
            for (int j = 0; j < currentSize; j++)
                board[i][j] = rand.nextInt(currentColorCount);

        previousAreaSize = calculateCurrentArea();
        playerScore = 0;
        cpuScore = 0;
        history.clear();
    }

    // ---------------- UNDO FEATURE LOGIC ----------------

    public void saveGameSnapshot() {
        history.push(new GameState(board, playerScore, cpuScore, previousAreaSize));
    }

    public boolean undoLastMove() {
        if (history.isEmpty()) return false;

        GameState previousState = history.pop();
        this.board = previousState.board;
        this.playerScore = previousState.playerScore;
        this.cpuScore = previousState.cpuScore;
        this.previousAreaSize = previousState.previousAreaSize;
        return true;
    }

    public boolean canUndo() {
        return !history.isEmpty();
    }
    // ----------------------------------------------------

    public void updateScore(boolean isPlayer) { 
        int currentArea = calculateCurrentArea();
        int gained = currentArea - previousAreaSize;
        if (gained > 0) {
            if (isPlayer) playerScore += gained;
            else cpuScore += gained;
        }
        previousAreaSize = currentArea;
    }

    public int calculateCurrentArea() {
        return calculateAreaForGrid(board, board[0][0]);
    }

    private int calculateAreaForGrid(int[][] grid, int targetColor) {
        boolean[][] visited = new boolean[currentSize][currentSize];
        Queue<Point> q = new LinkedList<>();
        if (grid[0][0] != targetColor) return 0;
        q.add(new Point(0, 0));
        visited[0][0] = true;
        int count = 0;
        while (!q.isEmpty()) {
            Point p = q.poll();
            count++;
            for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                int nx = p.x + d[0], ny = p.y + d[1];
                if (nx >= 0 && nx < currentSize && ny >= 0 && ny < currentSize &&
                    !visited[nx][ny] && grid[nx][ny] == targetColor) {
                    visited[nx][ny] = true;
                    q.add(new Point(nx, ny));
                }
            }
        }
        return count;
    }

    public void floodFillApply(int newColor) {
        int original = board[0][0];
        if (newColor == original) return;
        applyFlood(board, original, newColor);
    }

    private void applyFlood(int[][] targetBoard, int original, int newColor) {
        boolean[][] visited = new boolean[currentSize][currentSize];
        Queue<Point> q = new LinkedList<>();
        q.add(new Point(0, 0));
        visited[0][0] = true;
        while (!q.isEmpty()) {
            Point p = q.poll();
            targetBoard[p.x][p.y] = newColor;
            for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                int nx = p.x + d[0], ny = p.y + d[1];
                if (nx >= 0 && nx < currentSize && ny >= 0 && ny < currentSize &&
                    !visited[nx][ny] && targetBoard[nx][ny] == original) {
                    visited[nx][ny] = true;
                    q.add(new Point(nx, ny));
                }
            }
        }
    }

    public boolean isGameEnded() {
        int c = board[0][0];
        for (int[] r : board)
            for (int v : r)
                if (v != c) return false;
        return true;
    }

    // ================= UPGRADED MINIMAX CPU (Alternating Turns) =================

    private int[][] copyBoard(int[][] source) {
        int[][] copy = new int[currentSize][currentSize];
        for (int i = 0; i < currentSize; i++) {
            System.arraycopy(source[i], 0, copy[i], 0, currentSize);
        }
        return copy;
    }

    private List<Integer> getAdjacentColors(int[][] grid, int targetColor) {
        boolean[][] visited = new boolean[currentSize][currentSize];
        Queue<Point> q = new LinkedList<>();
        Set<Integer> adjacentColors = new HashSet<>();
        
        q.add(new Point(0, 0));
        visited[0][0] = true;
        
        while (!q.isEmpty()) {
            Point p = q.poll();
            for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                int nx = p.x + d[0], ny = p.y + d[1];
                if (nx >= 0 && nx < currentSize && ny >= 0 && ny < currentSize && !visited[nx][ny]) {
                    visited[nx][ny] = true;
                    if (grid[nx][ny] == targetColor) {
                        q.add(new Point(nx, ny)); 
                    } else {
                        adjacentColors.add(grid[nx][ny]); 
                    }
                }
            }
        }
        return new ArrayList<>(adjacentColors);
    }

    public int getBestColorTrueBacktracking(int depthLimit) {
        int originalColor = board[0][0];
        int currentBlobSize = calculateAreaForGrid(board, originalColor);
        int bestColor = -1;
        int bestNetScore = Integer.MIN_VALUE;

        List<Integer> validColorsToTest = getAdjacentColors(this.board, originalColor);
        
        if (validColorsToTest.isEmpty()) {
            return rand.nextInt(currentColorCount);
        }

        for (int c : validColorsToTest) {
            int[][] simulationBoard = copyBoard(this.board);
            applyFlood(simulationBoard, originalColor, c);
            
            int newBlobSize = calculateAreaForGrid(simulationBoard, c);
            int pointsGained = newBlobSize - currentBlobSize;

            // Dive into the future. The NEXT simulated turn belongs to the Player (isCPUTurn = false)
            int futureNet = minimax(simulationBoard, c, 1, depthLimit, false, newBlobSize);
            
            // The total advantage of making this move
            int totalNetScore = pointsGained + futureNet;

            if (totalNetScore > bestNetScore) {
                bestNetScore = totalNetScore;
                bestColor = c;
            }
        }

        return bestColor != -1 ? bestColor : validColorsToTest.get(0);
    }

    // Minimax assumes the Player will try to steal the best points, and the CPU will try to maximize its own.
    private int minimax(int[][] currentBoard, int currentColor, int currentDepth, int maxDepth, boolean isCPUTurn, int currentBlobSize) {
        if (currentDepth == maxDepth) {
            return 0; // End of our crystal ball
        }

        List<Integer> validColorsToTest = getAdjacentColors(currentBoard, currentColor);
        
        if (validColorsToTest.isEmpty()) {
            return 0;
        }

        int bestNetScoreAtThisLevel = isCPUTurn ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (int c : validColorsToTest) {
            int[][] nextBoardState = copyBoard(currentBoard);
            applyFlood(nextBoardState, currentColor, c);
            
            int newBlobSize = calculateAreaForGrid(nextBoardState, c);
            int pointsGained = newBlobSize - currentBlobSize;
            
            int futureNet = minimax(nextBoardState, c, currentDepth + 1, maxDepth, !isCPUTurn, newBlobSize);

            if (isCPUTurn) {
                // CPU wants the highest possible positive net score
                bestNetScoreAtThisLevel = Math.max(bestNetScoreAtThisLevel, pointsGained + futureNet);
            } else {
                // Player wants to hurt the CPU's net score by stealing points (making it negative)
                bestNetScoreAtThisLevel = Math.min(bestNetScoreAtThisLevel, -pointsGained + futureNet);
            }
        }

        return bestNetScoreAtThisLevel;
    }

 // ================= DP AREA-CALCULATING HINT =================
    Map<String, Integer> dp = new HashMap<>();

    public int getHintColor() {

        int originalColor = board[0][0];
        int bestColor = -1;
        int maxGain = -1;

        int currentSize = calculateAreaForGrid(board, originalColor);
        List<Integer> validColors = getAdjacentColors(board, originalColor);

        if (validColors.isEmpty()) {
            return -1;
        }

        for (int c : validColors) {

            int[][] simBoard = copyBoard(this.board);
            applyFlood(simBoard, originalColor, c);

            // convert board to string key for DP
            String key = boardToString(simBoard);	

            int newSize;

            if (dp.containsKey(key)) {
                newSize = dp.get(key);
            } else {
                newSize = calculateAreaForGrid(simBoard, c);
                dp.put(key, newSize);
            }

            int gain = newSize - currentSize;

            if (gain > maxGain) {
                maxGain = gain;
                bestColor = c;
            }
        }

        return bestColor;
    }
    public String boardToString(int[][] board) {

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                sb.append(board[i][j]);
            }
        }

        return sb.toString();
    }
    }
    
    
    