# TicTacToe — Low Level Design

## 1. Introduction

TicTacToe is a turn-based game that demonstrates object-oriented modelling, state management, round-robin scheduling and interchangeable winning algorithms. The design uses Java 21 and the Strategy pattern.

## 2. Requirements

- Configurable N × N board, N >= 3.
- Two or more players with unique IDs and playing symbols.
- Players are registered before gameplay begins.
- Players take turns in round-robin order.
- Only empty cells within board boundaries may be occupied.
- A complete row, column or main/anti-diagonal of one symbol wins.
- A full board without a winner is a draw.
- Invalid moves retain the current turn; terminal games reject further moves.

Scope: single-threaded, in-memory console game; no bots, undo, networking or persistence. The standard rule requires N matching symbols, not arbitrary K-in-a-row. Multiplayer support does not guarantee every player gets enough turns to win on a small board.

## 3. Design and responsibilities

| Component | Responsibility |
|---|---|
| Player | Immutable identity, name and symbol |
| Board | Cell storage, placement validation and occupancy |
| Move | Immutable record of player and coordinates |
| Game | Configuration, turns and lifecycle orchestration |
| GameStatus | IN_PROGRESS, WIN or DRAW |
| WinningStrategy | Winning-rule contract |
| StandardWinningStrategy | Latest-move-based N-in-a-row detection |
| Main | Console interaction and dependency assembly |

## 4. UML class diagram

```mermaid
classDiagram
    direction TB
    class Game {
        -Board board
        -Deque~Player~ players
        -WinningStrategy winningStrategy
        -GameStatus status
        -Player winner
        +makeMove(int row, int col) void
        +getCurrentPlayer() Player
        +getStatus() GameStatus
        +getWinner() Player
        +displayBoard() void
    }
    class Board {
        -int size
        -Character[][] grid
        -int occupiedCells
        +isValidMove(int row, int col) boolean
        +placePiece(int row, int col, Character piece) void
        +getPiece(int row, int col) Character
        +getSize() int
        +isFull() boolean
        +displayBoard() void
    }
    class Player {
        -String playerId
        -String name
        -Character playingPiece
    }
    class Move {
        <<record>>
        +player() Player
        +row() int
        +col() int
    }
    class GameStatus {
        <<enumeration>>
        IN_PROGRESS
        WIN
        DRAW
    }
    class WinningStrategy {
        <<interface>>
        +checkWinner(Board board, Move move) boolean
    }
    class StandardWinningStrategy {
        +checkWinner(Board board, Move move) boolean
    }
    Game "1" *-- "1" Board
    Game "1" --> "2..*" Player : manages turns
    Game --> GameStatus
    Game --> WinningStrategy
    Game ..> Move : creates
    Move --> Player
    WinningStrategy ..> Board
    WinningStrategy ..> Move
    WinningStrategy <|.. StandardWinningStrategy
    Main ..> Game
```

## 5. Core design decisions

- `Character[][]` represents empty cells using `null`; dynamic symbols avoid a fixed X/O enum. Compare wrapper values with `Objects.equals`, not reference identity.
- `ArrayDeque<Player>` supports round-robin turns in amortised O(1) time. Copy the incoming queue and do not expose mutable game internals.
- An occupancy counter avoids repeatedly scanning the board to detect a draw.
- A Java record represents a move without unnecessary mutable state.
- Constructor injection selects a winning strategy without coupling the game to its implementation.

## 6. Illustrative implementation

### Board validation

```java
public boolean isValidMove(int row, int col) {
    return row >= 0 && row < size
            && col >= 0 && col < size
            && grid[row][col] == null;
}

public void placePiece(int row, int col, Character piece) {
    Objects.requireNonNull(piece);
    if (!isValidMove(row, col)) {
        throw new IllegalArgumentException("Invalid move");
    }
    grid[row][col] = piece;
    occupiedCells++;
}

public boolean isFull() {
    return occupiedCells == size * size;
}
```

### Winning strategy

A newly completed winning line must contain the latest move. Only its row, column and eligible diagonals need consideration.

```java
public interface WinningStrategy {
    boolean checkWinner(Board board, Move move);
}

public class StandardWinningStrategy implements WinningStrategy {
    @Override
    public boolean checkWinner(Board board, Move move) {
        int row = move.row(), col = move.col();
        int n = board.getSize();
        Character piece = move.player().getPlayingPiece();
        boolean r = true, c = true;
        boolean d = row == col;
        boolean a = row + col == n - 1;
        for (int i = 0; i < n; i++) {
            r &= Objects.equals(board.getPiece(row, i), piece);
            c &= Objects.equals(board.getPiece(i, col), piece);
            d &= Objects.equals(board.getPiece(i, i), piece);
            a &= Objects.equals(board.getPiece(i, n - 1 - i), piece);
        }
        return r || c || d || a;
    }
}
```

The strategy assumes a valid move has already been placed and no previous move ended the game.

### Game orchestration

```java
public void makeMove(int row, int col) {
    if (status != GameStatus.IN_PROGRESS) {
        throw new IllegalStateException("Game has already ended");
    }
    Player player = players.getFirst();
    board.placePiece(row, col, player.getPlayingPiece());
    Move move = new Move(player, row, col);
    if (winningStrategy.checkWinner(board, move)) {
        winner = player;
        status = GameStatus.WIN;
    } else if (board.isFull()) {
        status = GameStatus.DRAW;
    } else {
        players.addLast(players.removeFirst());
    }
}
```

Validate board size, non-null strategy and players, unique player IDs and symbols, at least two players, and no more players than cells at construction. Reject blank identities and whitespace/control symbols. Keep the board and queue private; do not allow mid-game player registration. The strategy is trusted not to mutate the board or throw during valid gameplay.

## 7. Execution flow

```mermaid
sequenceDiagram
    actor Client
    participant G as Game
    participant B as Board
    participant W as WinningStrategy
    Client->>G: makeMove(row, col)
    G->>G: Validate status and identify current player
    G->>B: placePiece(row, col, symbol)
    alt Invalid move
        B-->>G: IllegalArgumentException
        G-->>Client: Reject and retain turn
    else Valid move
        B-->>G: Piece placed
        G->>W: checkWinner(board, move)
        W-->>G: Winning result
        alt Win
            G->>G: Record winner and WIN
        else No win
            G->>B: isFull()
            B-->>G: Full or not full
            alt Full
                G->>G: Set DRAW
            else Not full
                G->>G: Rotate queue
            end
        end
    end
```

```mermaid
stateDiagram-v2
    [*] --> IN_PROGRESS
    IN_PROGRESS --> IN_PROGRESS : Non-terminal or rejected move
    IN_PROGRESS --> WIN : Winning move
    IN_PROGRESS --> DRAW : Full board without winner
    WIN --> [*]
    DRAW --> [*]
```

Check for a win before checking for a draw: the last empty cell may complete a winning line.

Illustrative final board (dots denote empty cells):

```text
X | X | X
O | O | .
. | . | .
Winner: Player 1
```

## 8. SOLID principles

| Principle | Application |
|---|---|
| SRP | Board owns placement; Game owns lifecycle; strategy owns winning rules |
| OCP | New compatible winning algorithms can be introduced independently |
| LSP | Strategies must honour the same winning-check contract |
| ISP | Focused single-method strategy interface |
| DIP | Game depends on WinningStrategy abstraction |

## 9. Complexity analysis

N = board dimension; P = number of players.

| Operation | Time |
|---|---|
| Validate/place piece | O(1) |
| Check board full | O(1) |
| Rotate turn | O(1) amortised |
| Check winner | O(N) |
| Complete move | O(N) |
| Display board | O(N²) |
| Validate players | O(P) expected |

Board storage O(N²), player queue O(P), winning-check auxiliary space O(1). Console rendering is separate from move complexity.

## 10. Edge cases and testing

| Scenario | Expected result |
|---|---|
| Negative or oversized coordinates | Reject without changing turn |
| Occupied cell | Reject without changing occupancy |
| Duplicate symbols or IDs | Reject configuration |
| Fewer than two players | Reject configuration |
| Row, column, either diagonal | WIN |
| Full board without winning line | DRAW |
| Winning move on final cell | WIN, not DRAW |
| Move after termination | Reject |
| Three distinct players | Round-robin order |
| Non-ASCII boxed symbols with equal values | Compare by value |
| Larger board | Require N matching symbols |
| Original queue modified after construction | Game queue unaffected |

## 11. Advantages and limitations

The design supports dynamic symbols, multiple players and configurable board dimensions without subclassing players. The winning strategy is replaceable, and the game owns its lifecycle. It assumes trusted strategies and single-threaded execution. Board rendering is kept simple for console practice; a separate presentation layer may be useful for GUI or web clients.

Possible extensions: K-in-a-row rules, per-player row/column counters (O(1) winner check with O(P × N) counter storage), bots, move history and undo. Stateful strategies need game-specific state and reset semantics. These are not required for the basic design.

## 12. Interview takeaway

Start with requirements, model ownership and invariants, then choose data structures and abstractions. Use a queue for turns, a counter for draw detection, and the latest move for efficient winning checks. Prefer value equality for boxed symbols. Avoid unnecessary factories, singleton instances and inheritance.

Reference: Concept && Coding — TicTacToe LLD topic (playlist).
