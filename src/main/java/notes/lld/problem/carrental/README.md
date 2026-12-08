# Car Rental System — Low Level Design

## 1. Introduction

A car rental system manages vehicles across rental stores, allows customers to reserve vehicles for specified periods, and handles pickup, return, billing and payment. The key design challenge is maintaining consistent reservation and vehicle states while preventing overlapping bookings.

## 2. Requirements and scope

- Multiple stores with location-based discovery.
- Cars and motorcycles classified as budget, ordinary or luxury.
- Inventory browsing by vehicle type, class and current availability.
- Advance reservations with non-overlapping rental periods.
- Cancellation before pickup, pickup and return.
- Hourly and daily billing with late-return penalties.
- Simulated cash and UPI payments with retry support and duplicate-payment prevention.

Assume an in-memory, single-threaded system, same-store returns, registered users, pickup within the agreed period and inventory changes only when no outstanding reservations exist. Real payment gateways, persistence and distributed concurrency are outside scope.

## 3. Core entities

| Component | Responsibility |
|---|---|
| CarRentalSystem | Store discovery and top-level store/user registry |
| Store | Reservation availability, booking, pickup, return and payment coordination |
| VehicleInventory | Vehicle lookup, browsing and inventory management |
| Vehicle | Vehicle identity, category and current operational status |
| Location | Store address and city |
| User | Customer identity and driving licence |
| Reservation | Booked interval, lifecycle and billing policy |
| Bill | Calculated amount and payment state |
| BillingStrategy | Rental charge calculation |
| PaymentStrategy | Payment processing outcome |

## 4. UML class diagram

```mermaid
classDiagram
    direction TB
    class CarRentalSystem {
        -List~Store~ stores
        -List~User~ users
        +getStore(int storeId) Store
        +getStoresByCity(String city) List~Store~
    }
    class Store {
        -int storeId
        -Location location
        -VehicleInventory inventory
        -List~Reservation~ reservations
        +checkAvailability(vehicleId, from, till) boolean
        +reserve(vehicleId, user, from, till, strategy) Reservation
        +pickup(int reservationId)
        +cancel(int reservationId)
        +submit(reservationId, submitTime) Bill
        +pay(bill, paymentType)
    }
    class VehicleInventory {
        -List~Vehicle~ vehicles
        +getVehicle(int vehicleId) Vehicle
        +getAvailableVehicles() List~Vehicle~
        +searchVehiclesByType(type) List~Vehicle~
        +searchVehiclesByClass(category) List~Vehicle~
    }
    class Vehicle {
        -int vehicleId
        -String numberPlate
        -VehicleType vehicleType
        -VehicleClass vehicleClass
        -VehicleStatus status
    }
    class Location {
        -String address
        -String city
        -String state
        -String pin
    }
    class User {
        -int userId
        -String userName
        -String drivingLicence
    }
    class Reservation {
        -int reservationId
        -LocalDateTime from
        -LocalDateTime till
        -LocalDateTime submitTime
        -ReservationStatus reservationStatus
        +pickup()
        +cancel()
        +completeAndBill(submitTime) Bill
    }
    class Bill {
        -BigDecimal amount
        -PaymentStatus paymentStatus
        +pay(PaymentType paymentType)
    }
    class BillingStrategy {
        <<interface>>
        +calculateAmount(Reservation reservation) BigDecimal
    }
    class PaymentStrategy {
        <<interface>>
        +pay(BigDecimal amount) boolean
    }
    CarRentalSystem o-- Store
    CarRentalSystem o-- User
    Store --> Location
    Store *-- VehicleInventory
    VehicleInventory o-- Vehicle
    Store o-- Reservation
    Reservation --> User
    Reservation --> Vehicle
    Reservation --> BillingStrategy
    Reservation ..> Bill : creates
    Bill --> Reservation
    Bill --> PaymentStrategy
    BillingStrategy <|.. HourlyBillingStrategy
    BillingStrategy <|.. DailyBillingStrategy
    PaymentStrategy <|.. CashPaymentStrategy
    PaymentStrategy <|.. UPIPaymentStrategy
```

### Domain states

| Enum | Values |
|---|---|
| VehicleType | CAR, MOTORCYCLE |
| VehicleClass | LUXURY, ORDINARY, BUDGET |
| VehicleStatus | AVAILABLE, RESERVED, INACTIVE |
| ReservationStatus | SCHEDULED, IN_PROGRESS, COMPLETED, CANCELED |
| PaymentType | CASH, UPI |
| PaymentStatus | PENDING, SUCCESS, FAILED |

`RESERVED` represents a physically rented vehicle in this design, not every future booking.

## 5. Reservation availability

Treat booked periods as half-open intervals `[from, till)`. Two intervals overlap only when both conditions hold:

```java
boolean overlaps = existingFrom.isBefore(requestedTill)
        && existingTill.isAfter(requestedFrom);
```

Reject invalid periods where the start is not strictly before the end. Check reservations for the same vehicle, excluding canceled and completed reservations. Inactive vehicles cannot be booked. A future booking may be accepted while a vehicle is currently rented if the scheduled intervals do not overlap. Actual availability must be checked again at pickup to handle late returns.

Example: an existing 10:00–13:00 booking conflicts with 12:00–14:00, but not 13:00–15:00.

## 6. Reservation and payment lifecycle

```mermaid
stateDiagram-v2
    [*] --> SCHEDULED
    SCHEDULED --> IN_PROGRESS : pickup
    SCHEDULED --> CANCELED : cancel
    IN_PROGRESS --> COMPLETED : return and generate bill
    COMPLETED --> [*]
    CANCELED --> [*]
```

Pickup requires a scheduled reservation and an available vehicle. Return requires an in-progress reservation and a valid submission time. Generate the bill and complete the reservation before releasing the vehicle. A completed reservation cannot generate another bill through the return operation.

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> SUCCESS : payment succeeds
    PENDING --> FAILED : payment fails
    FAILED --> SUCCESS : retry succeeds
    FAILED --> FAILED : retry fails
    SUCCESS --> [*]
```

Payment is independent of vehicle return. A failed payment does not keep a returned vehicle occupied. Successful bills cannot be paid again.

## 7. Billing and payment strategies

```java
public interface BillingStrategy {
    BigDecimal calculateAmount(Reservation reservation);
}

public interface PaymentStrategy {
    boolean pay(BigDecimal amount);
}
```

Billing uses the scheduled rental duration, rounded up to whole hours or 24-hour days, with a minimum of one unit. Late return duration is rounded separately and charged at twice the standard rate. Early return does not reduce the booked charge under this policy.

| Rate component | Hourly | Daily |
|---|---:|---:|
| Car | 100 | 400 |
| Motorcycle | 50 | 200 |
| Luxury | 150 | 300 |
| Ordinary | 100 | 200 |
| Budget | 50 | 100 |

Standard rate = vehicle type rate + vehicle class rate.

Total = booked units × standard rate + late units × standard rate × 2.

Example: a budget car booked for three hours and returned 30 minutes late costs ₹450 + ₹300 = ₹750. A luxury car booked for two days and returned on time costs ₹1,400.

Cash and UPI strategies simulate successful payment. The boolean contract supports failure and retry, although the current concrete strategies always return true.

## 8. Execution flow

```mermaid
sequenceDiagram
    actor Customer
    participant S as Store
    participant I as VehicleInventory
    participant R as Reservation
    participant V as Vehicle
    participant B as BillingStrategy
    participant Bill
    participant P as PaymentStrategy
    Customer->>S: reserve(vehicleId, user, from, till, strategy)
    S->>I: getVehicle(vehicleId)
    S->>S: Check booking conflicts
    alt Vehicle available for interval
        S->>R: Create scheduled reservation
        S-->>Customer: Reservation
    else Conflict or inactive vehicle
        S-->>Customer: Reject booking
    end
    Customer->>S: pickup(reservationId)
    S->>R: pickup()
    S->>V: Set RESERVED
    Customer->>S: submit(reservationId, submitTime)
    S->>R: completeAndBill(submitTime)
    R->>B: calculateAmount(reservation)
    B-->>R: Amount
    R->>Bill: Create pending bill
    R-->>S: Bill
    S->>V: Set AVAILABLE
    S-->>Customer: Bill
    Customer->>S: pay(bill, paymentType)
    S->>Bill: pay(paymentType)
    Bill->>P: pay(amount)
    P-->>Bill: Payment outcome
```

## 9. Design principles

- **Strategy:** interchangeable hourly/daily billing and cash/UPI payment implementations.
- **SRP:** inventory, reservation lifecycle, billing and payment have distinct responsibilities.
- **OCP:** new billing policies can implement the existing interface. New payment types also require updating the enum and selection switch in the current design.
- **DIP:** reservation billing depends on an interface rather than concrete billing algorithms. Bill uses a strategy interface but directly selects concrete payment implementations.
- **Encapsulation:** lifecycle methods enforce state transitions rather than exposing unrestricted reservation status setters.

## 10. Complexity

Let S be the number of stores, V the number of vehicles in a store and R the number of reservations in a store.

| Operation | Time |
|---|---|
| Store lookup or city search | O(S) |
| Vehicle lookup or inventory filtering | O(V) |
| Reservation availability and booking | O(V + R) |
| Reservation lookup, pickup, cancellation or return | O(R) |
| Billing calculation and simulated payment | O(1) |

Storage is linear in the number of stores, users, vehicles and reservations. Search results require additional space proportional to the number of matches.

## 11. Essential test cases

- Reject overlapping bookings and accept adjacent bookings.
- Reject zero-length or reversed reservation intervals.
- Allow rebooking after cancellation.
- Reject pickup of an inactive or already rented vehicle.
- Reject cancellation after pickup and repeated return.
- Verify partial-unit billing and late penalties.
- Reject duplicate successful payment.
- Verify inventory operations do not throw after successful changes.

## 12. Limitations and interview takeaways

Current inventory searches are browsing operations, not date-aware searches. Date-specific availability is checked separately. Late returns may disrupt subsequent bookings, so pickup checks physical availability. Inventory administration is assumed not to remove or deactivate vehicles with outstanding reservations. The system does not enforce registered-user membership or real-time pickup windows. Payment failure is supported by the interface but not simulated by the current concrete strategies.

For concurrent bookings, the availability check and reservation insertion must be atomic. A database-backed implementation would need appropriate transactional conflict protection. These are extensions rather than requirements for the single-threaded interview version.

The central design distinction is between **scheduled availability**, **physical vehicle occupancy**, and **payment state**. Keep these separate and enforce valid transitions before adding advanced abstractions.
