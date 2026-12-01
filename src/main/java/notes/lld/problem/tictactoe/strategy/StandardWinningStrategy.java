package notes.lld.problem.tictactoe.strategy;

import notes.lld.problem.tictactoe.model.Board;
import notes.lld.problem.tictactoe.model.Move;

import java.util.Objects;

public class StandardWinningStrategy implements WinningStrategy {
    @Override
    public boolean checkWinner(Board board, Move move) {
        int row = move.row();
        int col = move.col();
        int size = board.getSize();
        Character piece = move.player().getPlayingPiece();

        boolean rowWin = true;
        boolean colWin = true;
        boolean diagonalWin = row == col;
        boolean antiDiagonalWin = row + col == size - 1;

        for (int i = 0; i < size; i++) {
            if (!Objects.equals(board.getPiece(row, i), piece)) {
                rowWin = false;
            }
            if (!Objects.equals(board.getPiece(i, col), piece)) {
                colWin = false;
            }
            if (!Objects.equals(board.getPiece(i, i), piece)) {
                diagonalWin = false;
            }
            if (!Objects.equals(board.getPiece(i, size - 1 - i), piece)) {
                antiDiagonalWin = false;
            }
        }
        return rowWin || colWin || diagonalWin || antiDiagonalWin;
    }
}
