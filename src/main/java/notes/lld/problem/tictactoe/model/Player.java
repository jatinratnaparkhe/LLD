package notes.lld.problem.tictactoe.model;

import java.util.Objects;

public class Player {

    private final String playerId;
    private final String name;
    private final Character playingPiece;

    public Player(String playerId, String name, Character playingPiece) {
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(name);
        Objects.requireNonNull(playingPiece);
        if (playerId.isBlank() || name.isBlank()) {
            throw new IllegalArgumentException("Player ID and name cannot be blank");
        }

        if (Character.isWhitespace(playingPiece) || Character.isISOControl(playingPiece)) {
            throw new IllegalArgumentException("Invalid playing piece");
        }
        this.playerId = playerId;
        this.name = name;
        this.playingPiece = playingPiece;
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getName() {
        return name;
    }

    public Character getPlayingPiece() {
        return playingPiece;
    }
}
