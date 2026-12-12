# HashMap — Low-Level Design

## 1. Overview

A HashMap stores key-value pairs and uses hashing to locate entries efficiently. A bucket array provides direct access to collision chains, while dynamic resizing maintains a bounded load factor under normal growth.

## 2. Requirements

- Generic keys and values; unique keys based on logical equality.
- Insert, update, retrieve and check the existence of keys.
- Support null keys and null values.
- Resolve collisions using separate chaining.
- Maintain power-of-two capacity and resize dynamically.
- Expose size, capacity and emptiness.

Removal, treeification and thread safety are outside the scope of this basic design.

## 3. UML Class Diagram

```mermaid
classDiagram
    class MyHashMap~K,V~ {
        -int DEFAULT_INITIAL_CAPACITY$
        -int MAXIMUM_CAPACITY$
        -float DEFAULT_LOAD_FACTOR$
        -Entry[] hashTable
        -int size
        -int threshold
        +MyHashMap()
        +MyHashMap(int capacity)
        -tableSizeFor(int capacity) int
        +hash(K key) int
        -getIndex(K key) int
        -resize() void
        +put(K key, V value) void
        +get(K key) V
        +containsKey(K key) boolean
        +size() int
        +capacity() int
        +isEmpty() boolean
    }
    class Entry~K,V~ {
        ~K key
        ~V value
        ~Entry next
    }
    MyHashMap "1" *-- "0..*" Entry : stores
    Entry "0..1" --> "0..1" Entry : next
```

`Entry` is a static nested class containing an immutable key reference, a mutable value and a reference to the next entry.

## 4. Core Concepts

### Capacity calculation

The default capacity is 16 (`1 << 4`), and the maximum capacity is `1 << 30`. A requested non-negative capacity is rounded up to the nearest power of two, subject to these bounds (minimum 1). Negative capacities are rejected.

```java
int n = capacity - 1;
n |= n >>> 1;
n |= n >>> 2;
n |= n >>> 4;
n |= n >>> 8;
n |= n >>> 16;
return (n < 0) ? 1 : (n >= MAXIMUM_CAPACITY) ? MAXIMUM_CAPACITY : n + 1;
```

Subtracting one prevents an existing power of two from being doubled. The shifts propagate the highest set bit to the right; adding one produces the required power of two.

### Hash spreading and bucket indexing

```java
int h;
int hash = key == null ? 0 : (h = key.hashCode()) ^ (h >>> 16);
int index = hash & (capacity - 1);
```

Hash spreading mixes higher bits into lower bits to improve bucket distribution. The bitwise AND extracts the lower bits needed for a valid bucket index when capacity is a power of two.

### Collision handling — separate chaining

Each bucket holds a reference to the head of a singly linked list. Distinct keys mapping to the same index coexist in that chain.

```text
Capacity = 16
Bucket 1 -> [1, A] -> [17, B] -> [33, C] -> null
```

Key equality is checked using `Objects.equals()`, which supports null keys and logically equal objects. Equal keys must have equal hash codes. Keys should not change in ways that affect equality or hashing while stored in the map.

## 5. Dynamic Resizing

| Term | Meaning |
| --- | --- |
| Capacity | Number of buckets |
| Size | Number of unique mappings |
| Load factor | Default growth factor threshold: 0.75 |
| Threshold | Floor of capacity × load factor, except at maximum capacity |

A new mapping increments size; updating an existing key does not. When `size > threshold`, capacity doubles and entries are redistributed.

| Capacity | Threshold | Resize at size |
| ---: | ---: | ---: |
| 4 | 3 | 4 |
| 16 | 12 | 13 |
| 32 | 24 | 25 |
| 64 | 48 | 49 |

At maximum capacity, the threshold becomes `Integer.MAX_VALUE` to prevent further growth.

### Rehashing

1. Preserve the old bucket array and allocate a new array with twice the capacity.
2. Traverse every old collision chain, saving the original next reference before modifying it.
3. Calculate each entry's index using the new capacity.
4. Insert existing entries at the head of their destination chains in constant time per entry.
5. Recalculate the threshold without changing size.

```java
Entry<K, V> nextNode = node.next;
int newIndex = getIndex(node.key);
node.next = hashTable[newIndex];
hashTable[newIndex] = node;
node = nextNode;
```

Saving and following `nextNode` is essential because head insertion overwrites the original link. Existing entries are reused rather than recreated. Relative chain order may change; HashMap does not guarantee ordering.

```mermaid
flowchart TD
    A[Insert new mapping] --> B[Increment size]
    B --> C{Size exceeds threshold?}
    C -- No --> D[Done]
    C -- Yes --> E{Maximum capacity reached?}
    E -- Yes --> F[Disable further growth]
    E -- No --> G[Double capacity]
    G --> H[Redistribute existing entries]
    H --> I[Update threshold]
    I --> D
    F --> D
```

### Example

```text
Before resize: capacity 4, size 4
Bucket 1 -> 1 -> 5 -> 9
Bucket 3 -> 3

After resize: capacity 8, size 4
Bucket 1 -> 9 -> 1
Bucket 3 -> 3
Bucket 5 -> 5
```

## 6. Operations

| Operation | Behaviour |
| --- | --- |
| put | Update an equal key or insert a new mapping; resize if required |
| get | Return the matching value or null |
| containsKey | Check whether a mapping exists, even if its value is null |
| size | Return the number of unique mappings |
| capacity | Return the bucket array length |
| isEmpty | Check whether size is zero |

## 7. Complexity

| Operation | Expected / amortized | Worst case |
| --- | --- | --- |
| put | O(1) amortized | O(n + c) |
| get / containsKey | O(1) | O(n) |
| resize | O(n + c) | O(n + c) |
| size / capacity / isEmpty | O(1) | O(1) |

Here, `n` is the number of entries and `c` is the bucket capacity. Expected constant-time access assumes good hash distribution and a bounded load factor. Resizing at the threshold is O(n) because capacity is proportional to size. Geometric growth makes the total redistribution cost linear across a sequence of insertions. Space complexity is O(n + c), including the temporary bucket arrays during resizing.

## 8. Comparison with Java HashMap

Java HashMap also uses power-of-two capacities, hash spreading and load-factor-based resizing. Its implementation additionally supports removal, iteration, lazy allocation, cached node hashes and treeification of sufficiently large collision chains under appropriate conditions.

When doubling capacity, Java can use `hash & oldCapacity` to decide whether an entry stays at its original index or moves to `oldIndex + oldCapacity`. A basic implementation can instead recompute the index for each entry.

## 9. Revision Takeaways

- Hash spreading and bucket indexing are distinct operations.
- Separate chaining resolves collisions without overwriting distinct keys.
- Size counts mappings, not occupied buckets.
- Updating an existing key must not increase size.
- Resizing requires redistribution, not simply copying the bucket array.
- Preserve the old next reference before relinking a node.
- Dynamic resizing provides expected amortized O(1) insertion under good hash distribution.
