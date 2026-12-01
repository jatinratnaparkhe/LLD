package notes.lld.problem.tictactoe.model;

import java.util.Objects;

public class Board {

    private final int size;
    private final Character[][] grid;
    private int occupiedCells;

    public Board(int size) {
        if(size < 3) {
            throw new IllegalArgumentException("Not enough board grid size");
        }
        this.size = size;
        this.grid = new Character[size][size];
        this.occupiedCells = 0;
    }

    public boolean isValidMove(int row, int col) {
        if(row < 0 || row >= size || col < 0 || col >= size) {
            return false;
        }
        return grid[row][col] == null;
    }

    public void placePiece(int row, int col, Character piece) {
        Objects.requireNonNull(piece);
        if(!isValidMove(row, col)) {
            throw new IllegalArgumentException("Invalid move: cell is occupied or out of bounds");
        }
        grid[row][col] = piece;
        occupiedCells++;
    }

    public Character getPiece(int row, int col) {
        return grid[row][col];
    }

    public boolean isFull() {
        return (occupiedCells == (size * size));
    }

    public void displayBoard() {
        for(int i = 0; i < size; i++) {
            for(int j = 0; j < size; j++) {
                System.out.print("| " + (grid[i][j] == null ? " " : grid[i][j]) + " ");
            }
            System.out.println("|");
        }
    }

    public int getSize() {
        return size;
    }
}