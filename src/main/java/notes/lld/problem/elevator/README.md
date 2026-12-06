# Elevator System — Low Level Design

## 1. Introduction

An elevator system coordinates multiple elevators, assigns pickup requests and schedules destination stops while maintaining movement direction and door state.

The primary design challenges are resource allocation, request scheduling and consistent state transitions.

## 2. Requirements and scope

- Configurable number of floors and elevators (floors numbered from 0).
- External requests specify a pickup floor and UP or DOWN direction.
- Internal requests specify an elevator and destination floor.
- Direction-aware elevator selection and LOOK-style scheduling.
- Queue unassigned requests and retry them on subsequent simulation steps.
- Prevent movement while doors are open.
- Single-threaded, discrete-step simulation rather than real hardware control.

## 3. Core design

Separate **elevator selection** (which elevator handles a pickup) from **stop scheduling** (in which order an elevator serves requests).

| Component | Responsibility |
| --- | --- |
| ElevatorSystem | Validate requests, allocate elevators and coordinate simulation steps |
| Elevator | Maintain movement state and schedule stops |
| Door | Maintain open or closed state |
| ExternalRequest | Represent pickup floor and requested direction |
| InternalRequest | Represent elevator ID and destination floor (optional request model) |
| ElevatorSelectionStrategy | Define the allocation contract |
| NearestElevatorStrategy | Select the nearest eligible elevator |
| Direction | UP, DOWN, IDLE |
| ElevatorStatus | MOVING, STOPPED |
| DoorStatus | OPEN, CLOSED |

## 4. UML class diagram

```mermaid
classDiagram
    direction TB
    class ElevatorSystem {
        -int totalFloors
        -int totalElevators
        -List~Elevator~ elevators
        -Queue~ExternalRequest~ pendingRequests
        -ElevatorSelectionStrategy selectionStrategy
        +requestElevator(int floor, Direction direction)
        +selectFloor(int id, int floor)
        +step()
        +hasPendingWork() boolean
    }
    class Elevator {
        -int elevatorId
        -int totalFloors
        -int currentFloor
        -Direction direction
        -ElevatorStatus status
        -Door door
        -NavigableSet~Integer~ internalStops
        -NavigableSet~Integer~ upStops
        -NavigableSet~Integer~ downStops
        +addInternalRequest(int floor)
        +addExternalRequest(ExternalRequest request)
        +moveOneStep()
        +hasPendingRequests() boolean
        -updateDirection()
        -shouldStop() boolean
        -serveCurrentFloor()
    }
    class Door {
        -DoorStatus status
        +open()
        +close()
        +getStatus() DoorStatus
    }
    class ExternalRequest {
        <<record>>
        +int floor
        +Direction direction
    }
    class ElevatorSelectionStrategy {
        <<interface>>
        +selectElevator(elevators, request) Optional~Elevator~
    }
    class NearestElevatorStrategy {
        +selectElevator(elevators, request) Optional~Elevator~
    }
    ElevatorSystem "1" *-- "1..*" Elevator
    Elevator "1" *-- "1" Door
    ElevatorSystem --> ElevatorSelectionStrategy
    ElevatorSelectionStrategy <|.. NearestElevatorStrategy
    ElevatorSystem --> ExternalRequest : queues
    Elevator ..> ExternalRequest : accepts
    ElevatorSelectionStrategy ..> Elevator
    ElevatorSelectionStrategy ..> ExternalRequest
```

The internal request record is not required by the current workflow because `selectFloor(id, floor)` passes the destination directly. It is therefore omitted from the relationship diagram.

## 5. State management

Direction describes intended travel, while status describes whether the elevator is moving or stopped. A stopped elevator can retain its direction while passengers board.

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> MovingUp : Request above
    Idle --> MovingDown : Request below
    Idle --> DoorOpen : Serve current floor
    MovingUp --> DoorOpen : Serve stop
    MovingDown --> DoorOpen : Serve stop
    DoorOpen --> Stopped : Close door
    Stopped --> MovingUp : Continue upward
    Stopped --> MovingDown : Continue downward
    Stopped --> DoorOpen : Another eligible pickup here
    Stopped --> Idle : No pending stops
```

This is a conceptual lifecycle diagram, not a separate State pattern implementation.

## 6. Scheduling and illustrative implementation

### Elevator selection — Strategy pattern

An idle elevator is eligible. A non-idle elevator is eligible when its direction matches the requested direction and the pickup floor has not been passed. Select the eligible elevator with minimum absolute floor distance. If none qualifies, queue the request.

```java
public interface ElevatorSelectionStrategy {
    Optional<Elevator> selectElevator(
            List<Elevator> elevators, ExternalRequest request);
}
```

### Stop scheduling — LOOK-style algorithm

FIFO is simple but can cause unnecessary travel. LOOK-style scheduling continues toward outstanding requests and reverses when no further requests remain in that direction. Unlike SCAN, it need not travel to the building boundary.

```java
NavigableSet<Integer> internalStops = new TreeSet<>();
NavigableSet<Integer> upStops = new TreeSet<>();
NavigableSet<Integer> downStops = new TreeSet<>();
```

- Internal stops can be served in either direction.
- UP and DOWN pickups retain their requested direction.
- TreeSet deduplicates stops within each collection and supports sorted navigation.
- `higher(floor)` and `lower(floor)` return the nearest strictly greater and smaller elements, respectively.

Example: starting at floor 2 moving UP, with an UP pickup at 3, a DOWN pickup at 4 and an internal stop at 6, the service order is 3, 6, 4. The elevator passes floor 4 on the upward journey and serves its DOWN pickup on the return.

### Pending request retry

Process only the number of requests present at the beginning of each step. Requeue unsuccessful assignments rather than repeatedly processing the same request in an unbounded loop.

```java
int count = pendingRequests.size();
for (int i = 0; i < count; i++) {
    ExternalRequest request = pendingRequests.remove();
    if (!assignRequest(request)) {
        pendingRequests.offer(request);
    }
}
```

## 7. Execution flow

```mermaid
sequenceDiagram
    actor Passenger
    participant S as ElevatorSystem
    participant A as SelectionStrategy
    participant E as Elevator
    Passenger->>S: requestElevator(floor, direction)
    S->>S: Validate request
    S->>A: selectElevator(elevators, request)
    A-->>S: Optional Elevator
    alt Eligible elevator found
        S->>E: addExternalRequest(request)
    else No eligible elevator
        S->>S: Queue request for retry
    end
    loop Simulation steps
        S->>S: Retry pending requests
        S->>E: moveOneStep()
    end
```

```mermaid
flowchart TD
    A[Simulation step] --> B{Door open?}
    B -->|Yes| C[Close door and finish step]
    B -->|No| D{Pending stops?}
    D -->|No| E[Set IDLE and STOPPED]
    D -->|Yes| F[Update direction]
    F --> G{Serve current floor?}
    G -->|Yes| H[Remove eligible stops and open door]
    G -->|No| I[Move one floor]
    I --> J[Update direction]
    J --> K{Serve new floor?}
    K -->|Yes| H
    K -->|No| L[Finish step]
```

## 8. Design principles and patterns

- **SRP:** Allocation, movement and door state have distinct responsibilities.
- **OCP:** New allocation strategies can be introduced without changing the orchestration workflow.
- **DIP:** ElevatorSystem depends on the selection strategy interface.
- **Composition:** An elevator owns a door and the system owns its elevators.
- **Encapsulation:** Scheduling collections remain internal to each elevator.

Strategy is the implemented design pattern. Observer for displays and State for complex lifecycle behaviour are possible extensions, not requirements.

## 9. Complexity analysis

Let E be the number of elevators, R the number of stops per elevator and Q the number of queued external requests.

| Operation | Time complexity |
| --- | --- |
| Elevator selection | O(E) |
| Elevator lookup by ID | O(E) |
| Add or remove a scheduled stop | O(log R) |
| Direction update or elevator step | O(log R) |
| Retry pending requests | O(Q × (E + log R)) |
| Complete system step | O(Q × (E + log R) + E × log R) |

Space complexity: O(E + total scheduled stops + Q). Queue duplicate checking is O(Q).

## 10. Edge cases and verification

| Scenario | Expected behaviour |
| --- | --- |
| Current-floor request | Serve without unnecessary movement |
| Duplicate destination | Store one stop per elevator collection |
| Opposite-direction pickup | Retain until appropriate direction |
| No eligible elevator | Queue and retry |
| Open door | Close before further movement |
| All stops completed | Return to IDLE after closing door |
| Invalid floor or direction | Reject request |
| UP at top floor or DOWN at ground | Reject request |
| Multiple elevators | Allocate according to selection strategy |

## 11. Limitations and extensions

- Allocation uses a distance heuristic, not estimated arrival time or load balancing. Multiple requests submitted before the first step can select the same idle elevator.
- Deduplication is local to each stop collection and pending queue, not global across elevators.
- Floor validation currently occurs through the system entry points. Public elevator request methods should also validate bounds if called directly.
- Internal destinations are not linked to individual passengers or confirmed pickups.
- Continuous incoming requests may delay direction reversal and cause starvation.
- Concurrency, capacity, emergency modes and hardware safety interlocks are outside this simulation's scope.

## 12. Interview takeaway

Start with a single elevator and FIFO requests. Introduce sorted stops when inefficient travel becomes a problem, then add multiple elevators and extract the allocation strategy when different selection policies are needed.

The key distinction is **selection chooses the elevator; scheduling chooses its next stop**. Preserve pickup direction, protect door and movement invariants, and avoid losing unassigned requests.
