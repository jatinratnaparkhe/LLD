package notes.lld.problem.snakenladder.model;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class Board {
    private final int totalCells;
    private final Map<Integer, Integer> jumps;

    public Board(int totalCells, int snakeCount, int ladderCount) {
        if(totalCells < 2) {
            throw new IllegalArgumentException("At least 2 cells are required");
        }
        this.totalCells = totalCells;
        this.jumps = new HashMap<>();
        generateJumps(snakeCount, ladderCount);
    }

    private void generateJumps(int snakes, int ladders) {
        if (snakes < 0 || ladders < 0 || (long) snakes + ladders > totalCells - 2 || (totalCells < 4 && (snakes > 0 || ladders > 0))) {
            throw new IllegalArgumentException("Invalid Snakes or Ladders count");
        }
        while(snakes > 0) {
            int snakeHead = ThreadLocalRandom.current().nextInt(2, totalCells);
            int snakeTail = ThreadLocalRandom.current().nextInt(1, snakeHead);
            if(jumps.containsKey(snakeHead))
                continue;
            jumps.put(snakeHead, snakeTail);
            snakes--;
        }
        while(ladders > 0) {
            int ladderStart = ThreadLocalRandom.current().nextInt(1, totalCells - 1);
            int ladderEnd = ThreadLocalRandom.current().nextInt(ladderStart + 1, totalCells);
            if(jumps.containsKey(ladderStart))
                continue;
            jumps.put(ladderStart, ladderEnd);
            ladders--;
        }
    }

    public boolean checkJump(int position) {
        return jumps.containsKey(position);
    }

    public int getUpdatedPosition(int position) {
        return jumps.get(position);
    }

    public int getTotalCells() {
        return totalCells;
    }
}
