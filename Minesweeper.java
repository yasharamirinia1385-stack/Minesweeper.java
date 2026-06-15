package com.mycompany.minesweeper;

import java.util.*;

public class Minesweeper {
    public static void main(String[] args) {
        int rows = 12;
        int cols = 12;
        int mines = 15;  

        System.out.println("==MINESWEEPER==");
        System.out.println("board Size: " + rows + " × " + cols);
        System.out.println("mines: " + mines);
        System.out.println("commands:");
        System.out.println(" r row col  → Reveal cell");
        System.out.println(" f row col  → Place / Remove flag\n");

        MinesweeperGame game = new MinesweeperGame(rows, cols, mines);
        Scanner sc = new Scanner(System.in);

        long startTime = 0;
        boolean gameStarted = false;

        while (true) {
            game.printVisibleBoard();

            if (gameStarted) {
                long elapsed = (System.currentTimeMillis() - startTime) / 1000;
                System.out.printf("Time: %d seconds\n", elapsed);
            }

            System.out.print("\nCommand (r/f) + row column: ");
            String command = sc.next().toLowerCase();

            int r = sc.nextInt();
            int c = sc.nextInt();

            if (!gameStarted) {
                startTime = System.currentTimeMillis();
                gameStarted = true;
            }

            int result;
            if (command.equals("f")) {
                result = game.toggleFlag(r, c);
            } else {
                result = game.reveal(r, c);
            }

            if (result == 2) {
                System.out.println("\n💥 AHHHHHHH");
                game.printFullBoard();
                break;
            } else if (result == 1) {
                long totalTime = (System.currentTimeMillis() - startTime) / 1000;
                System.out.println("\n🎉 YOU WON!");
                System.out.println("Total Time: " + totalTime + " seconds");
                game.printFullBoard();
                break;
            }
        }
        sc.close();
    }
}

// ====================== GAME LOGIC ======================
class MinesweeperGame {
    private final int ROWS, COLS, MINES;
    private int[][] board;
    private boolean[][] revealed;
    private boolean[][] flagged;
    private int revealedCount = 0;
    private int flaggedCount = 0;
    private final int totalSafeCells;

    public MinesweeperGame(int rows, int cols, int mines) {
        this.ROWS = rows;
        this.COLS = cols;
        this.MINES = mines;
        this.totalSafeCells = rows * cols - mines;
        
        board = new int[rows][cols];
        revealed = new boolean[rows][cols];
        flagged = new boolean[rows][cols];
        
        placeMines();
        calculateNumbers();
    }

    private void placeMines() {
        Random rand = new Random();
        int placed = 0;
        while (placed < MINES) {
            int r = rand.nextInt(ROWS);
            int c = rand.nextInt(COLS);
            if (board[r][c] != 15) {
                board[r][c] = 15;
                placed++;
            }
        }
    }

    private void calculateNumbers() {
        int[] dr = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dc = {-1, 0, 1, -1, 1, -1, 0, 1};
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == 15) continue;
                int count = 0;
                for (int d = 0; d < 8; d++) {
                    int nr = i + dr[d];
                    int nc = j + dc[d];
                    if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS && board[nr][nc] == 15) {
                        count++;
                    }
                }
                board[i][j] = count;
            }
        }
    }

    public int reveal(int r, int c) {
        if (r < 0 || r >= ROWS || c < 0 || c >= COLS || revealed[r][c] || flagged[r][c]) {
            System.out.println("This cell is already revealed or flagged!");
            return 0;
        }

        revealed[r][c] = true;
        revealedCount++;

        if (board[r][c] == 15) return 2;

        if (board[r][c] == 0) {
            floodFill(r, c);
        }

        if (revealedCount == totalSafeCells) return 1;
        return 0;
    }

    public int toggleFlag(int r, int c) {
        if (r < 0 || r >= ROWS || c < 0 || c >= COLS || revealed[r][c]) {
            System.out.println("Cannot place flag on revealed cell!");
            return 0;
        }
        flagged[r][c] = !flagged[r][c];
        if (flagged[r][c]) flaggedCount++;
        else flaggedCount--;
        return 0;
    }

    private void floodFill(int r, int c) {
        int[] dr = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dc = {-1, 0, 1, -1, 1, -1, 0, 1};
        for (int d = 0; d < 8; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];
            if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS && !revealed[nr][nc] && !flagged[nr][nc]) {
                revealed[nr][nc] = true;
                revealedCount++;
                if (board[nr][nc] == 0) {
                    floodFill(nr, nc);
                }
            }
        }
    }

    public void printVisibleBoard() {
        System.out.println("\nCurrent Board:");
        
        // Column numbers
        System.out.print("     ");
        for (int j = 0; j < COLS; j++) {
            System.out.printf("%3d", j);
        }
        System.out.println();
        
        System.out.print("    ");
        for (int j = 0; j < COLS; j++) {
            System.out.print("---");
        }
        System.out.println();

        for (int i = 0; i < ROWS; i++) {
            System.out.printf("%2d |", i);
            for (int j = 0; j < COLS; j++) {
                if (flagged[i][j]) {
                    System.out.print(" F ");
                } else if (revealed[i][j]) {
                    if (board[i][j] == 0) {
                        System.out.print(" . ");
                    } else {
                        System.out.print(" " + board[i][j] + " ");
                    }
                } else {
                    System.out.print(" ■ ");
                }
            }
            System.out.println();
        }
        System.out.println("Flags: " + flaggedCount + " / " + MINES);
    }

    public void printFullBoard() {
        System.out.println("\nFull Board (Mines Revealed):");
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == 15) {
                    System.out.print(" * ");
                } else if (board[i][j] == 0) {
                    System.out.print(" . ");
                } else {
                    System.out.print(" " + board[i][j] + " ");
                }
            }
            System.out.println();
        }
    }
}