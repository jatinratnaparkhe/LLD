package notes.lld.problem.snakenladder.strategy;

import notes.lld.problem.snakenladder.model.Player;

import java.util.List;

public interface WinningStrategy {
    boolean checkWin(List<Player> players, List<Player> winners);
}
