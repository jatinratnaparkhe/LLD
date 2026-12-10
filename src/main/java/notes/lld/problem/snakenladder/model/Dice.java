package notes.lld.problem.snakenladder.model;

import java.util.concurrent.ThreadLocalRandom;

public class Dice {
    private final int diceCount;

    public Dice(int diceCount) {
        if(diceCount < 1) {
            throw new IllegalArgumentException("At least one dice is required");
        }
        this.diceCount = diceCount;
    }

    public int rollDice() {
        int dices = 0;
        int totalRoll = 0;
        while(dices < diceCount) {
            totalRoll += ThreadLocalRandom.current().nextInt(1, 7);
            dices++;
        }
        return totalRoll;
    }
}
