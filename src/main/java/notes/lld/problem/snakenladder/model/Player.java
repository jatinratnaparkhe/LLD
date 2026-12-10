package notes.lld.problem.snakenladder.model;

import java.util.Objects;

public class Player {
    private final String id;
    private int currentPosition;

    public Player(String id) {
        this.id = Objects.requireNonNull(id);
        this.currentPosition = 0;
    }

    public String getId() {
        return id;
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(int currentPosition) {
        this.currentPosition = currentPosition;
    }
}
