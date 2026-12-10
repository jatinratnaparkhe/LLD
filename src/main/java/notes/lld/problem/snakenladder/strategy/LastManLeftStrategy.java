package notes.lld.problem.snakenladder.strategy;

import notes.lld.problem.snakenladder.model.Player;

import java.util.List;

public class LastManLeftStrategy implements WinningStrategy {
    @Override
    public boolean checkWin(List<Player> players, List<Player> winners) {
        return players.size() == 1;
    }
}
