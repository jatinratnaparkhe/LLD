package notes.lld.problem.tictactoe;

import notes.lld.problem.tictactoe.enums.GameStatus;
import notes.lld.problem.tictactoe.model.Player;
import notes.lld.problem.tictactoe.strategy.StandardWinningStrategy;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Player player1 = new Player("P1", "Player 1", 'X');
        Player player2 = new Player("P2", "Player 2", 'O');
        Deque<Player> players = new ArrayDeque<>();
        players.add(player1);
        players.add(player2);
        Game game = new Game(3, players, new StandardWinningStrategy());

        try (Scanner scanner = new Scanner(System.in)) {
            while (game.getStatus() == GameStatus.IN_PROGRESS) {
                game.displayBoard();
                Player currentPlayer = game.getCurrentPlayer();
                System.out.println(currentPlayer.getName() + "'s turn");
                System.out.print("Enter row and column: ");
                if (!scanner.hasNextLine()) {
                    return;
                }
                String[] input = scanner.nextLine().trim().split("\\s+");
                try {
                    if (input.length != 2) {
                        throw new IllegalArgumentException("Enter two coordinates");
                    }
                    int row = Integer.parseInt(input[0]);
                    int col = Integer.parseInt(input[1]);
                    game.makeMove(row, col);
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
            game.displayBoard();
            if (game.getStatus() == GameStatus.WIN) {
                System.out.println("Winner: " + game.getWinner().getName());
            } else {
                System.out.println("Game Draw!");
            }
        }
    }
}
