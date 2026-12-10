# Snake and Ladder Game — Low Level Design

## 1. Introduction
Snake and Ladder is a turn-based board game in which players roll dice, move forward and encounter snakes (backward jumps) or ladders (forward jumps). A configurable winning policy determines when play ends.

## 2. Requirements
- Configurable board size, player count, dice count and number of snakes and ladders.
- Round-robin turns and one jump per move.
- Unique jump starting cells and valid jump directions.
- First-finisher or last-player-left termination policy.
- Console-based, single-threaded simulation.

**Rule assumption:** A roll reaching or exceeding the final cell finishes the player. This avoids the exact-roll deadlock possible with multiple dice. Players start at position 0. Random boards are not guaranteed to be solvable, so a bounded simulation is useful.

## 3. Design approach
Use a map from jump origin to destination rather than a separate object for each cell. A deque maintains active players, and a list records finish order. The Strategy pattern separates game termination from movement rules.

## 4. UML class diagram
```mermaid
classDiagram
    class Player {
        -String id
        -int currentPosition
        +getCurrentPosition() int
        +setCurrentPosition(int position)
    }
    class Board {
        -int totalCells
        -Map~Integer,Integer~ jumps
        -generateJumps(int snakes, int ladders)
        +checkJump(int position) boolean
        +getUpdatedPosition(int position) int
        +getTotalCells() int
    }
    class Dice {
        -int diceCount
        +rollDice() int
    }
    class Game {
        -Board board
        -Dice dice
        -Deque~Player~ players
        -List~Player~ winners
        -WinningStrategy winningStrategy
        +startGame()
        -playMove(Player player)
        -updatePlayerQueue()
    }
    class WinningStrategy {
        <<interface>>
        +checkWin(List~Player~ players, List~Player~ winners) boolean
    }
    class SingleWinnerStrategy
    class LastManLeftStrategy
    Game --> Board
    Game *-- Dice
    Game *-- Player : active and finished
    Game --> WinningStrategy
    WinningStrategy <|.. SingleWinnerStrategy
    WinningStrategy <|.. LastManLeftStrategy
```

## 5. Participants
| Class | Responsibility |
|---|---|
| Player | Identity and current position |
| Board | Board bounds and jump lookup |
| Dice | Sum independent six-sided dice rolls |
| Game | Coordinate turns, movement and finish order |
| WinningStrategy | Determine whether the game should end |
| SingleWinnerStrategy | Stop after the first finisher |
| LastManLeftStrategy | Stop when only one active player remains |

## 6. Illustrative implementation

### Jump representation
A map entry `17 -> 4` represents a snake, while `8 -> 24` represents a ladder. Generate distinct origins, reject negative or excessive counts, and ensure each destination is strictly lower or higher as appropriate. Keep the final cell free of jumps. Generate the board once during construction.

### Movement
```java
int next = (int) Math.min((long) player.getCurrentPosition() + dice.rollDice(),
                          board.getTotalCells());
if (board.checkJump(next)) {
    next = board.getUpdatedPosition(next);
}
player.setCurrentPosition(next);
```
For normal dice counts this is sufficient. Validate that the maximum possible dice sum fits in an int if accepting arbitrary configuration values.

### Round-robin scheduling
```java
Player player = players.removeFirst();
if (player.getCurrentPosition() == board.getTotalCells()) {
    winners.add(player);
} else {
    players.addLast(player);
}
```
A finished player is removed permanently. The next active player must not be rotated prematurely.

### Winning policy
```java
public interface WinningStrategy {
    boolean checkWin(List<Player> players, List<Player> winners);
}
```
The first-finisher policy returns `!winners.isEmpty()`. The last-player-left policy returns `players.size() == 1`. Evaluate the policy after recording the finisher and updating the active queue. Keep strategy evaluation free of printing and state changes.

## 7. Execution flow
```mermaid
sequenceDiagram
    actor Client
    participant G as Game
    participant D as Dice
    participant B as Board
    participant W as WinningStrategy
    Client->>G: startGame()
    loop Until winning condition or turn limit
        G->>D: rollDice()
        D-->>G: Total roll
        G->>B: Check landing position
        B-->>G: Jump destination if present
        G->>G: Update player position
        alt Player finishes
            G->>G: Record winner and remove player
        else Player remains active
            G->>G: Rotate player to queue tail
        end
        G->>W: checkWin(activePlayers, winners)
        W-->>G: Termination decision
    end
    G-->>Client: Finish order or turn limit reached
```

Illustrative output (random rolls and board layout vary):
```text
P1 rolled: 5
P1 -> 5
Encountered Ladder
P1 -> 24
...
P2 Finished!
GAME FINISHED!
Position 1 : P2
```

## 8. Design principles and patterns
- **SRP:** Board, Dice, Player and Game have distinct responsibilities.
- **OCP:** New termination policies can implement WinningStrategy without changing movement logic.
- **DIP:** Game depends on the WinningStrategy abstraction.
- **Composition:** Game coordinates board, dice and players rather than inheriting their behavior.

## 9. Complexity
Let P be player count, J jump count, D dice count and T turns played.

| Operation | Complexity |
|---|---|
| Dice roll | O(D) |
| Jump lookup | O(1) average |
| Queue rotation | O(1) amortized |
| Built-in winning checks | O(1) |
| Turn with defensive list snapshots | O(D + P) |
| Game execution | O(T × (D + P)) |
| Stored game state | O(P + J) |

Random rejection-based board generation has no fixed worst-case retry bound. Sampling unique origins without replacement is an optional improvement.

## 10. Edge cases and limitations
- Reject fewer than two players, nonpositive dice counts and invalid board or jump counts.
- Prevent self-jumps and duplicate origins.
- Keep finished players out of the active queue.
- Allow one jump per turn, avoiding recursive jump cycles.
- With multiple dice, exact landing can leave a player permanently stuck. Use the stated reach-or-exceed rule or explicitly choose another rule.
- Dense random jump layouts can make the final cell unreachable. A turn limit prevents endless simulation but does not prove board solvability.
- Random outcomes are nondeterministic. A fixed board and controllable dice are useful extensions for unit tests.
- No extra turns for sixes, multiplayer networking or persistence in this scope.

## 11. Interview takeaway
Start with four core entities: Player, Board, Dice and Game. Use a map for jumps, a deque for turn order and a Strategy for variable winning conditions. Clarify movement and termination rules before coding. Correct state transitions matter more than additional abstractions.
