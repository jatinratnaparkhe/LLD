# Design a HashMap

## 1. Overview

A HashMap stores key-value pairs and uses hashing to locate entries efficiently. A basic implementation consists of an array of buckets, with linked lists for resolving collisions through separate chaining.

## 2. Requirements

- Support generic key and value types.
- Insert new mappings and update existing keys.
- Retrieve values and check whether a key exists.
- Support null keys and null values.
- Handle collisions using separate chaining.
- Support configurable initial capacity, rounded up to a power of two and capped at the maximum capacity.

Dynamic resizing, removal, treeification and thread safety are outside the scope of this fixed-capacity design.

## 3. UML Class Diagram

```mermaid
classDiagram
    class MyHashMap~K,V~ {
        -int DEFAULT_INITIAL_CAPACITY$
        -int MAXIMUM_CAPACITY$
        -Entry[] hashTable
        +MyHashMap()
        +MyHashMap(int capacity)
        -tableSizeFor(int capacity) int
        +hash(K key) int
        -getIndex(K key) int
        +put(K key, V value) void
        +get(K key) V
        +containsKey(K key) boolean
    }
    class Entry~K,V~ {
        ~K key
        ~V value
        ~Entry next
    }
    MyHashMap "1" *-- "0..*" Entry : stores entries
    Entry "0..1" --> "0..1" Entry : next
```

## 4. Core Concepts

### Capacity calculation

A power-of-two capacity enables efficient bucket indexing using bitwise AND. The default capacity is 16 and the maximum is 2^30. Zero requested capacity becomes one; negative capacity is invalid.

The bit-propagation algorithm subtracts one, spreads the highest set bit to the right using unsigned shifts and OR operations, and adds one. This preserves capacities that are already powers of two.

### Hash spreading

```java
int h = key.hashCode();
int hash = h ^ (h >>> 16);
```

Mixing higher bits into lower bits helps distribute keys across buckets. A null key has hash zero. Hash spreading does not guarantee collision-free hashing.

### Bucket index

```java
int index = hash & (capacity - 1);
```

For power-of-two capacities, the mask selects the low-order bits and produces a valid non-negative index even for negative hashes.

### Collision handling — separate chaining

Multiple distinct keys can map to the same bucket. Each bucket holds the head of a singly linked list.

```text
Capacity = 16

Bucket 0 -> null
Bucket 1 -> [1, Java] -> [17, Spring] -> [33, Kafka] -> null
Bucket 2 -> null
...
```

### Key equality

Keys are matched by logical equality rather than reference identity. `Objects.equals()` handles null keys safely. Equal keys must have equal hash codes, and keys should not change in ways that affect equality or hashing while stored.

## 5. Operations

| Operation | Behaviour |
|---|---|
| `put(key, value)` | Locate the bucket, update an equal key or append a new entry. |
| `get(key)` | Search the bucket and return its matching value, or null if absent. |
| `containsKey(key)` | Search the bucket and return whether a matching key exists. |

`containsKey()` cannot be implemented as `get(key) != null` because a present key may map to a null value.

## 6. Complexity Analysis

Let `n` be the number of entries, `m` the bucket count and `alpha = n/m` the load factor. Assuming constant-time key hashing and equality:

| Operation | Expected (uniform hashing) | Worst case |
|---|---|---|
| put | O(1 + alpha) | O(n) |
| get | O(1 + alpha) | O(n) |
| containsKey | O(1 + alpha) | O(n) |
| Hash spreading / capacity calculation | O(1) | O(1) |

Space complexity: O(m + n). With a bounded load factor, expected lookup and insertion are O(1). A fixed-capacity map does not automatically maintain that bound.

## 7. Illustrative Output

```text
Key 1: Java
Key 17: Spring
Key 33: Kafka
Updated key 17: Spring Boot
Contains key 33: true
Missing key 99: null
Contains key 99: false
Null key: Null key
Contains null key: true
Key 2: null
Contains key 2: true
Negative key: Negative key
Equal string key update: 200
Zero initial capacity: Works
Invalid capacity: Capacity cannot be negative
```

## 8. Key Takeaways

- Hash spreading and bucket indexing are separate operations.
- Separate chaining resolves collisions without requiring unique hash codes.
- Logical equality prevents duplicate mappings for equal keys.
- A production HashMap maintains its load factor through resizing; Java HashMap can also treeify heavily populated buckets under suitable conditions.
