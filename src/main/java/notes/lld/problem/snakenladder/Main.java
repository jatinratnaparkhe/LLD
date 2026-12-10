package notes.lld.problem.snakenladder;

import notes.lld.problem.snakenladder.model.Board;
import notes.lld.problem.snakenladder.strategy.SingleWinnerStrategy;
import notes.lld.problem.snakenladder.strategy.LastManLeftStrategy;

public class Main {

    public static void main(String[] args) {
        // Scenario 1: First player to finish wins
        System.out.println("\n===== SINGLE WINNER GAME =====");
        Board board1 = new Board(100, 5, 5);
        Game game1 = new Game(board1, 1, 3, new SingleWinnerStrategy());
        game1.startGame();

        // Scenario 2: Continue until one player remains
        System.out.println("\n===== LAST MAN LEFT GAME =====");
        Board board2 = new Board(50, 4, 4);
        Game game2 = new Game(board2, 2, 4, new LastManLeftStrategy());
        game2.startGame();
    }
}
