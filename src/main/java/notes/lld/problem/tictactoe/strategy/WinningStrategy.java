package notes.lld.problem.tictactoe.strategy;

import notes.lld.problem.tictactoe.model.Board;
import notes.lld.problem.tictactoe.model.Move;

public interface WinningStrategy {
    boolean checkWinner(Board board, Move move);
}
