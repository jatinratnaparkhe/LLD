# Proxy Design Pattern

> Category: Structural Design Pattern

## Definition

The Proxy pattern provides a substitute or intermediary for another object to control access to it. Both the proxy and the real subject expose the same interface.

## Problem

Direct access to an object may be undesirable when authorization, lazy initialization, remote communication or caching is required. Embedding these responsibilities in the real object can mix access-management concerns with business logic.

## Solution

Introduce a proxy implementing the same subject interface. The proxy performs the required checks or additional work and delegates permitted requests to the real subject.

## UML Class Diagram

```mermaid
classDiagram
    class Subject {
        <<interface>>
        +request()
    }
    class RealSubject {
        +request()
    }
    class Proxy {
        -Subject realSubject
        +request()
    }
    class Client
    Subject <|.. RealSubject
    Subject <|.. Proxy
    Proxy --> Subject : delegates
    Client ..> Subject : uses
```

## Key Components

| Component | Responsibility |
|---|---|
| Subject | Common interface for the proxy and real subject |
| Real Subject | Performs the actual operation |
| Proxy | Controls access and delegates requests |
| Client | Interacts through the subject interface |

## Example: Employee Access Control

A protection proxy can restrict employee data operations according to a client's role.

| Operation | ADMIN | USER | Other roles |
|---|---|---|---|
| Create | Allowed | Denied | Denied |
| Delete | Allowed | Denied | Denied |
| Get | Allowed | Allowed | Denied |

```mermaid
classDiagram
    class EmployeeDao {
        <<interface>>
        +create(client, employee) void
        +delete(client, employeeId) void
        +get(client, employeeId) EmployeeDo
    }
    class EmployeeDaoImpl {
        +create(client, employee) void
        +delete(client, employeeId) void
        +get(client, employeeId) EmployeeDo
    }
    class EmployeeDaoProxy {
        -EmployeeDao employeeDaoObj
        +create(client, employee) void
        +delete(client, employeeId) void
        +get(client, employeeId) EmployeeDo
    }
    class EmployeeManager {
        +List~EmployeeDo~ employees$
        +getEmployee(employeeId) EmployeeDo$
        +printEmployees() void$
    }
    class EmployeeDo {
        -int id
        -String name
        +getId() int
        +getName() String
    }
    class Main
    EmployeeDao <|.. EmployeeDaoImpl
    EmployeeDao <|.. EmployeeDaoProxy
    EmployeeDaoProxy --> EmployeeDao : delegates
    EmployeeDaoImpl ..> EmployeeManager : uses
    EmployeeManager "1" --> "0..*" EmployeeDo : stores
    Main ..> EmployeeDaoProxy : uses
```

## Request Flow

```mermaid
flowchart TD
    A[Client request] --> B[Proxy]
    B --> C{Access permitted?}
    C -->|Yes| D[Real Subject]
    D --> E[Perform operation]
    C -->|No| F[Access denied]
```

Illustrative Java logic:

```java
public void create(String role, EmployeeDo employee) throws Exception {
    if ("ADMIN".equals(role)) {
        realSubject.create(role, employee);
        return;
    }
    throw new Exception("Access Denied");
}
```

Illustrative outcomes:

```text
ADMIN CREATE -> Success
USER GET     -> Success
USER DELETE  -> Access Denied
```

This is an educational example, not a security boundary. Production authorization must use authenticated identity and prevent bypass of the protected operations.

## Types of Proxy

| Type | Purpose |
|---|---|
| Protection Proxy | Controls access based on permissions |
| Virtual Proxy | Delays creation of expensive objects until needed |
| Remote Proxy | Represents an object in another process or system |
| Caching Proxy | Reuses previously computed or fetched results |

## Advantages and Trade-offs

- Separates access control and other intermediary concerns from business logic.
- Preserves the subject interface and supports transparent substitution.
- Can introduce additional indirection, complexity or latency.

## Proxy vs Decorator vs Adapter

| Pattern | Primary intent |
|---|---|
| Proxy | Control access to an object |
| Decorator | Add responsibilities or behavior to an object |
| Adapter | Convert an incompatible interface into an expected interface |

## Interview Revision

- Structural pattern based on composition and delegation.
- Proxy and Real Subject share a common interface.
- Proxy can decide whether and when to delegate a request.
- Common use cases: authorization, lazy loading, caching and remote services.
- Mnemonic: **Proxy = controlled access to the real object.**
