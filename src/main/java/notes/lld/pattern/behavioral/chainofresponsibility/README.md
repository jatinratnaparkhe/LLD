# Chain of Responsibility Design Pattern

> Behavioral Design Pattern

## 1. Introduction

Chain of Responsibility passes a request through a chain of handlers.
Each handler decides whether to process the request or forward it to the
next handler. The sender does not need to know which concrete handler
will process it.

## 2. Problem Statement

A logging system supports INFO, DEBUG and ERROR messages. A central
logger containing every handling rule becomes coupled to concrete
logging behaviors and must be modified whenever a new handler is
introduced.

## 3. Approach and Solution

- Define a common handler abstraction with a reference to the next
  handler.
- Implement concrete handlers for individual request types.
- Assemble the chain through constructor injection.
- Process a matching request locally or forward it to the next handler.
- Terminate safely when no next handler exists.

## 4. UML Class Diagram

``` mermaid
classDiagram
    direction TB
    class LogProcessor {
        <<abstract>>
        -LogProcessor nextLogProcessor
        +log(int logLevel, String message) void
    }
    class InfoLogProcessor {
        +log(int logLevel, String message) void
    }
    class DebugLogProcessor {
        +log(int logLevel, String message) void
    }
    class ErrorLogProcessor {
        +log(int logLevel, String message) void
    }
    LogProcessor <|-- InfoLogProcessor
    LogProcessor <|-- DebugLogProcessor
    LogProcessor <|-- ErrorLogProcessor
    LogProcessor --> "0..1" LogProcessor : next handler
```

The self-association represents the optional successor. The inheritance
arrows represent concrete handlers extending the abstract handler.

## 5. Class and Interface Responsibilities

| Participant              | Responsibility                                                 |
|--------------------------|----------------------------------------------------------------|
| Handler (`LogProcessor`) | Defines the request contract and common forwarding logic.      |
| Concrete handlers        | Handle supported requests or delegate to the successor.        |
| Client                   | Assembles the chain and submits requests to its first handler. |

## 6. Illustrative Implementation

``` java
public abstract class LogProcessor {
    public static final int ERROR = 1;
    public static final int DEBUG = 2;
    public static final int INFO = 3;

    private final LogProcessor nextLogProcessor;

    protected LogProcessor(LogProcessor nextLogProcessor) {
        this.nextLogProcessor = nextLogProcessor;
    }

    public void log(int logLevel, String message) {
        if (nextLogProcessor != null) {
            nextLogProcessor.log(logLevel, message);
        }
    }
}
```

A representative concrete handler:

``` java
public class ErrorLogProcessor extends LogProcessor {
    public ErrorLogProcessor(LogProcessor nextLogProcessor) {
        super(nextLogProcessor);
    }

    @Override
    public void log(int logLevel, String message) {
        if (logLevel == ERROR) {
            System.out.println("[ERROR] " + message);
        } else {
            super.log(logLevel, message);
        }
    }
}
```

INFO and DEBUG handlers follow the same structure with their respective
levels. Integer constants are sufficient for the example; an enum is an
optional type-safe alternative.

## 7. Execution Flow

``` mermaid
sequenceDiagram
    actor Client
    participant I as InfoLogProcessor
    participant D as DebugLogProcessor
    participant E as ErrorLogProcessor
    Client->>I: log(ERROR, message)
    I->>D: Forward request
    D->>E: Forward request
    E->>E: Handle ERROR
    E-->>D: Return
    D-->>I: Return
    I-->>Client: Return
```

A chain can be assembled as
`InfoLogProcessor -> DebugLogProcessor -> ErrorLogProcessor -> null`.
INFO stops at the first handler, DEBUG at the second, and ERROR at the
third. Unsupported levels reach the end and are ignored in this example.

### Sample Output

``` text
[ERROR] NullPointerException
DEBUG: Prepared SQL Statement : select * from dual
INFO: LogProcessor implemented successfully
```

The first line is a log message, not a thrown exception. This example
routes exact log levels rather than implementing severity thresholds.

## 8. Design Principles Applied

- **Single Responsibility Principle:** Each handler owns its handling
  rule.
- **Open/Closed Principle:** New handlers can be added without modifying
  existing handlers, although chain assembly and supported request types
  may need updating.
- **Dependency Inversion Principle:** Handlers depend on the common
  handler abstraction.
- **Loose coupling:** The sender does not select the concrete receiver.

## 9. Advantages and Limitations

| Advantages                            | Limitations                               |
|---------------------------------------|-------------------------------------------|
| Separates sender from receiver        | Requests may remain unhandled             |
| Extensible and configurable chain     | Handler order can affect behavior         |
| Avoids a central dispatch conditional | Long chains add traversal overhead        |
| Reuses independent handlers           | Recursive forwarding consumes stack space |

For a chain of N handlers, worst-case request processing takes O(N) time
and O(N) call stack space with recursive forwarding. The chain itself
occupies O(N) space.

## 10. When to Use

- Logging and request routing.
- Approval and escalation workflows.
- GUI event propagation.
- Request validation and middleware pipelines (variants may allow
  multiple handlers to process a request).

## 11. Interview Takeaways

- The client submits a request to the head of the chain without
  selecting its receiver.
- A handler may process or forward a request. This example stops at the
  first match; other variants allow processing and forwarding.
- The end-of-chain behavior must be explicit: ignore, reject or provide
  a fallback.
- **Chain of Responsibility vs Strategy:** Strategy selects an
  interchangeable algorithm; Chain of Responsibility traverses candidate
  handlers.
- **Chain of Responsibility vs Observer:** Observer notifies registered
  subscribers; a chain delegates requests through ordered successors.

**Key takeaway:** Pass the request along until an appropriate handler
takes responsibility.
