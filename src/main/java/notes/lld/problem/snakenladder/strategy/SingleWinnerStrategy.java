package notes.lld.problem.snakenladder.strategy;

import notes.lld.problem.snakenladder.model.Player;

import java.util.List;

public class SingleWinnerStrategy implements WinningStrategy {
    @Override
    public boolean checkWin(List<Player> players, List<Player> winners) {
        return !winners.isEmpty();
    }
}
