# Parking Lot — Low Level Design

## 1. Problem and requirements
Design an in-memory, multi-floor parking lot supporting multiple entry/exit gates, bikes, cars and trucks, compatible spot allocation, tickets, hourly pricing, simulated payments and revenue tracking. Prevent duplicate parking and concurrent double allocation. Release a spot only after successful payment.

Assumptions: Java 21, single JVM, fixed floor configuration after setup, trusted callers and strategies, one shared ParkingLot instance per physical lot, no database or external payment integration.

## 2. Design approach
Separate domain entities from orchestration and variable algorithms. Use Strategy for allocation, pricing and payment; use constructor injection to compose the system. Avoid unnecessary inheritance and Singleton.

| Entity | Responsibility |
|---|---|
| Vehicle | Immutable registration and type |
| ParkingSpot | Compatibility and occupancy |
| Floor | Collection of spots |
| Ticket | Parking session and lifecycle |
| Payment | Transaction amount and lifecycle |
| ParkingLot | Atomic entry/checkout coordination and per-lot revenue |
| EntryGate / ExitGate | Delegate requests to the shared lot |

## 3. UML class diagram
```mermaid
classDiagram
    direction TB
    class ParkingLot {
        -String lotId
        -List~Floor~ floors
        -Map~String,Ticket~ activeTickets
        -BigDecimal earningPot
        -ParkingStrategy parkingStrategy
        -PricingStrategy pricingStrategy
        +parkVehicle(Vehicle) Ticket
        +unparkVehicle(String, PaymentStrategy) Payment
        +getEarningPot() BigDecimal
    }
    class Floor {
        -String floorId
        -List~ParkingSpot~ spots
        +addSpot(ParkingSpot)
        +getAvailableSpots() List~ParkingSpot~
    }
    class ParkingSpot {
        -String spotId
        -SpotType spotType
        -Vehicle parkedVehicle
        +isAvailable() boolean
        +canFit(Vehicle) boolean
        +park(Vehicle)
        +unpark()
    }
    class Vehicle {
        -String vehicleNumber
        -VehicleType vehicleType
    }
    class Ticket {
        -String ticketId
        -Instant entryTime
        -Instant exitTime
        -TicketStatus status
        +closeTicket(Instant)
    }
    class Payment {
        -String paymentId
        -String ticketId
        -BigDecimal amount
        -PaymentStatus status
        +markSuccessful()
        +markFailed()
    }
    class EntryGate {
        +enter(Vehicle) Ticket
    }
    class ExitGate {
        +exit(String, PaymentStrategy) Payment
    }
    ParkingLot "1" *-- "1..*" Floor
    Floor "1" *-- "1..*" ParkingSpot
    ParkingSpot --> "0..1" Vehicle : occupant
    ParkingLot --> "0..*" Ticket : active sessions
    Ticket --> "1" Vehicle
    Ticket --> "1" ParkingSpot
    EntryGate --> ParkingLot
    ExitGate --> ParkingLot
    ParkingLot ..> Payment : records successful amount
```

Composition denotes logical ownership; configuration must not be shared between independent lots.

### Strategy relationships
```mermaid
classDiagram
    class ParkingStrategy {
        <<interface>>
        +findSpot(List~Floor~, Vehicle) Optional~ParkingSpot~
    }
    class PricingStrategy {
        <<interface>>
        +calculateFee(Ticket, Instant) BigDecimal
    }
    class PaymentStrategy {
        <<interface>>
        +pay(String, BigDecimal) Payment
    }
    ParkingStrategy <|.. BestFitParking
    PricingStrategy <|.. HourlyPricing
    PaymentStrategy <|.. CashPayment
    PaymentStrategy <|.. UpiPayment
    ParkingLot --> ParkingStrategy
    ParkingLot --> PricingStrategy
    ParkingLot ..> PaymentStrategy
    PaymentStrategy ..> Payment
```

## 4. Compatibility and allocation
| Vehicle | Required capacity | Compatible spots | Hourly fee (INR) |
|---|---:|---|---:|
| BIKE | 1 | SMALL, MEDIUM, LARGE | 20 |
| CAR | 2 | MEDIUM, LARGE | 40 |
| TRUCK | 3 | LARGE | 80 |

Capacity is an immutable relative size rank, not a physical measurement. `SpotType.canFit(VehicleType)` compares capacity against required capacity. Occupancy is derived from `parkedVehicle == null`.

```java
public Optional<ParkingSpot> findSpot(List<Floor> floors, Vehicle vehicle) {
    return floors.stream()
            .flatMap(f -> f.getAvailableSpots().stream())
            .filter(s -> s.canFit(vehicle))
            .min(Comparator.comparingInt(s -> s.getSpotType().getCapacity()));
}
```
Best fit preserves larger spots for larger vehicles. Equal-size ties follow encounter order in this sequential implementation.

## 5. Entry workflow
```mermaid
sequenceDiagram
    actor Driver
    participant G as EntryGate
    participant L as ParkingLot
    participant A as ParkingStrategy
    participant S as ParkingSpot
    Driver->>G: enter(vehicle)
    G->>L: parkVehicle(vehicle)
    L->>L: Validate registration and duplicate entry
    L->>A: findSpot(floors, vehicle)
    A-->>L: Optional spot
    alt Compatible spot exists
        L->>S: park(vehicle)
        L->>L: Store active ticket
        L-->>G: Ticket
        G-->>Driver: Ticket
    else No compatible spot
        L-->>G: ParkingFullException
    end
```

```java
public synchronized Ticket parkVehicle(Vehicle vehicle) {
    Objects.requireNonNull(vehicle);
    if (activeTickets.values().stream().anyMatch(t ->
            t.getVehicle().getVehicleNumber().equals(vehicle.getVehicleNumber()))) {
        throw new IllegalStateException("Vehicle already parked");
    }
    ParkingSpot spot = parkingStrategy.findSpot(floors, vehicle)
            .orElseThrow(() -> new ParkingFullException("No compatible spot"));
    Ticket ticket = new Ticket(UUID.randomUUID().toString(), vehicle, spot, Instant.now());
    spot.park(vehicle);
    activeTickets.put(ticket.getTicketId(), ticket);
    return ticket;
}
```

## 6. Pricing and checkout
Use Instant and Duration; charge each started hour, minimum one hour. Reject negative durations. Use BigDecimal for money.

```java
Duration duration = Duration.between(ticket.getEntryTime(), exitTime);
if (duration.isNegative()) throw new IllegalArgumentException("Invalid exit time");
long hours = duration.toHours();
if (!duration.minusHours(hours).isZero()) hours++;
hours = Math.max(1, hours);
int rate = switch (ticket.getVehicle().getVehicleType()) {
    case BIKE -> 20;
    case CAR -> 40;
    case TRUCK -> 80;
};
return BigDecimal.valueOf(rate).multiply(BigDecimal.valueOf(hours));
```

```mermaid
sequenceDiagram
    actor Driver
    participant G as ExitGate
    participant L as ParkingLot
    participant R as PricingStrategy
    participant P as PaymentStrategy
    participant S as ParkingSpot
    Driver->>G: exit(ticketId, strategy)
    G->>L: unparkVehicle(ticketId, strategy)
    L->>L: Validate active ticket
    L->>R: calculateFee(ticket, exitTime)
    R-->>L: amount
    L->>P: pay(ticketId, amount)
    P-->>L: Payment
    alt SUCCESS
        L->>S: unpark()
        L->>L: Close ticket, remove active entry, record revenue
    else FAILED or PENDING
        L->>L: Retain ticket and occupancy
    end
    L-->>G: Payment
    G-->>Driver: Payment result
```

```java
public synchronized Payment unparkVehicle(String ticketId, PaymentStrategy strategy) {
    Objects.requireNonNull(strategy);
    Ticket ticket = activeTickets.get(ticketId);
    if (ticket == null || ticket.getStatus() != TicketStatus.ACTIVE)
        throw new IllegalArgumentException("Invalid or inactive ticket");
    Instant exitTime = Instant.now();
    BigDecimal amount = pricingStrategy.calculateFee(ticket, exitTime);
    Payment payment = Objects.requireNonNull(strategy.pay(ticketId, amount));
    if (!ticketId.equals(payment.getTicketId()) || amount.compareTo(payment.getAmount()) != 0)
        throw new IllegalStateException("Mismatched payment result");
    if (payment.getStatus() != PaymentStatus.SUCCESS) return payment;
    ticket.closeTicket(exitTime);
    ticket.getSpot().unpark();
    activeTickets.remove(ticketId);
    earningPot = earningPot.add(amount);
    return payment;
}
```
Payment strategies do not depend on ParkingLot. Revenue is an instance field updated under the lot lock. Cash and UPI are simulations; a failed attempt can be retried with a new Payment.

## 7. State and invariants
```mermaid
stateDiagram-v2
    [*] --> ACTIVE
    ACTIVE --> CLOSED : successful checkout
    CLOSED --> [*]
```
```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> SUCCESS
    PENDING --> FAILED
    SUCCESS --> [*]
    FAILED --> [*]
```
- One active ticket per normalised registration; one occupant per spot.
- Ticket closure validates ACTIVE status and exit time; no arbitrary setters.
- Payment amount is positive and immutable; only PENDING may transition to SUCCESS or FAILED.
- Copy collection inputs and return unmodifiable snapshots; these are shallow copies, not immutable entities.
- Keep configuration fixed after construction; use final strategy references or synchronise validated replacements.
- Treat entity mutation methods as internal workflow operations; stronger access boundaries are needed for untrusted clients.

## 8. Concurrency and complexity
Synchronise entry and checkout on the same lot instance. All occupancy changes must go through that instance. ConcurrentHashMap alone cannot make check/select/occupy/store atomic. Best-fit search O(N) for N spots; duplicate scan O(T) for T active tickets; ticket lookup expected O(1). Available-spot lists use O(N) temporary space in the worst case. Coarse locking serialises operations; acceptable for simulated payments, not remote calls.

## 9. SOLID and trade-offs
SRP: separate entities and algorithms. OCP: introduce strategies without changing orchestration. LSP: implementations must preserve strategy contracts. ISP: focused strategy interfaces. DIP: lot depends on interfaces. Adding vehicle types still requires updating compatibility/pricing rules. Avoid forcing Singleton, Factory or Observer without a requirement.

## 10. Illustrative output
Two floors, each with two spots of each size; immediate successful checkout:
```text
BIKE  -> F1-S1 -> 20
CAR   -> F1-S3 -> 40
TRUCK -> F1-S5 -> 80
CAR   -> F1-S3 -> 40 (reused)
Total revenue: 180
```
Actual ticket/payment IDs are UUIDs.

## 11. Test cases
| Scenario | Expected |
|---|---|
| Bike with small and large available | Small selected |
| Car with medium full | Large selected |
| Truck with only small available | ParkingFullException |
| Duplicate registration | Rejected |
| Invalid or reused ticket | Rejected |
| Failed payment | Spot occupied, ticket active, revenue unchanged |
| Successful retry | Spot released, revenue counted once |
| 0 / 60 / 60 minutes + 1 ns | 1 / 1 / 2 billable hours |
| Negative duration | Rejected |
| Two threads, one spot | Exactly one success |
| Two independent lots | Independent revenue |

## 12. Production extensions and interview takeaways
Use persistent tickets/payment records, database constraints and transactional allocation for multiple JVMs. Introduce checkout-in-progress state, idempotency keys and reconciliation for external payment calls; do not hold a global lock during network I/O. Inject Clock for deterministic tests. Availability display boards may use Observer; indexed free-spot collections can improve allocation. This example is an in-memory LLD, not a production payment system.

**Remember:** model responsibilities first, then relationships, then algorithms. Strategy isolates changing behavior; synchronization protects compound state transitions; encapsulation protects invariants.
