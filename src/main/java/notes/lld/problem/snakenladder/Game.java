package notes.lld.problem.snakenladder;

import notes.lld.problem.snakenladder.model.Board;
import notes.lld.problem.snakenladder.model.Dice;
import notes.lld.problem.snakenladder.model.Player;
import notes.lld.problem.snakenladder.strategy.WinningStrategy;

import java.util.*;

public class Game {
    private final Board board;
    private final Dice dice;
    private final Deque<Player> players;
    private final List<Player> winners;
    private boolean winner;
    private final WinningStrategy winningStrategy;

    public Game(Board board, int diceCount, int playersCount, WinningStrategy winningStrategy) {
        this.board = Objects.requireNonNull(board);
        this.dice = new Dice(diceCount);
        if(playersCount < 2) {
            throw new IllegalArgumentException("At least 2 players required to play");
        }
        this.players = new ArrayDeque<>();
        for(int i = 1; i <= playersCount; i++) {
            players.add(new Player("P" + i));
        }
        this.winners = new ArrayList<>();
        this.winner = false;
        this.winningStrategy = Objects.requireNonNull(winningStrategy);
    }

    public void startGame() {
        int turns = 0;
        int maxTurns = 100_000;
        while(!winner && turns++ < maxTurns) {
            Player player = findPlayerTurn();
            playMove(player);
            if(player.getCurrentPosition() == board.getTotalCells()) {
                winners.add(player);
                System.out.println("<<" + player.getId() + " FINISHED>>");
            }
            updatePlayerQueue();
            winner = winningStrategy.checkWin(List.copyOf(players), List.copyOf(winners));
        }
        System.out.println("GAME FINISHED!");
        for(int i = 0; i < winners.size(); i++) {
            System.out.println("Position " + (i + 1) + " : " + winners.get(i).getId());
        }
    }

    private void playMove(Player player) {
        int roll = dice.rollDice();
        System.out.println(player.getId() + " rolled: " + roll);
        int nextPosition = Math.min(player.getCurrentPosition() + roll, board.getTotalCells());
        System.out.println(player.getId() + " -> " + nextPosition);
        if(board.checkJump(nextPosition)) {
            int previousPosition = nextPosition;
            nextPosition = board.getUpdatedPosition(nextPosition);
            String event = previousPosition < nextPosition ? "Ladder" : "Snake";
            System.out.println("Encountered " + event);
            System.out.println(player.getId() + " -> " + nextPosition);
        }
        player.setCurrentPosition(nextPosition);
    }

    private Player findPlayerTurn() {
         return players.peekFirst();
    }

    private void updatePlayerQueue() {
        Player player = players.removeFirst();
        if (player.getCurrentPosition() != board.getTotalCells()) {
            players.addLast(player);
        }
    }
}
