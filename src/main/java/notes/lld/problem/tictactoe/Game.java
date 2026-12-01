package notes.lld.problem.tictactoe;

import notes.lld.problem.tictactoe.enums.GameStatus;
import notes.lld.problem.tictactoe.model.Board;
import notes.lld.problem.tictactoe.model.Move;
import notes.lld.problem.tictactoe.model.Player;
import notes.lld.problem.tictactoe.strategy.WinningStrategy;

import java.util.*;

public class Game {

    private final Board board;
    private final Deque<Player> players;
    private final WinningStrategy winningStrategy;
    private GameStatus status;
    private Player winner;

    public Game(int size, Deque<Player> players, WinningStrategy winningStrategy) {
        this.board = new Board(size);
        Objects.requireNonNull(players);
        if (players.size() < 2) {
            throw new IllegalArgumentException("At least two players are required");
        }

        if (players.size() > (long) size * size) {
            throw new IllegalArgumentException("Too many players for the board size");
        }
        Set<Character> pieces = new HashSet<>();
        Set<String> playerIds = new HashSet<>();
        for (Player player : players) {
            Objects.requireNonNull(player);
            if (!pieces.add(player.getPlayingPiece())) {
                throw new IllegalArgumentException("Duplicate playing piece");
            }
            if (!playerIds.add(player.getPlayerId())) {
                throw new IllegalArgumentException("Duplicate player ID");
            }
        }
        this.players = new ArrayDeque<>(players);
        this.winningStrategy = Objects.requireNonNull(winningStrategy);
        this.status = GameStatus.IN_PROGRESS;
    }

    public Player getCurrentPlayer() {
        return players.peekFirst();
    }

    public void makeMove(int row, int col) {
        if(status != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("Game has already ended");
        }
        Player player = Objects.requireNonNull(players.peekFirst());
        board.placePiece(row, col, player.getPlayingPiece());
        Move move = new Move(player, row, col);
        if(winningStrategy.checkWinner(board, move)) {
            this.winner = player;
            this.status = GameStatus.WIN;
            return;
        }
        if(board.isFull()) {
            this.status = GameStatus.DRAW;
            return;
        }
        players.addLast(players.removeFirst());
    }

    public void displayBoard() {
        board.displayBoard();
    }

    public WinningStrategy getWinningStrategy() {
        return winningStrategy;
    }

    public GameStatus getStatus() {
        return status;
    }

    public Player getWinner() {
        return winner;
    }
}
