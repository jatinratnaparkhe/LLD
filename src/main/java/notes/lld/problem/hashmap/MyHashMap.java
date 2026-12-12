package notes.lld.problem.hashmap;

import java.util.Objects;

public class MyHashMap<K, V> {
    private static final int DEFAULT_INITIAL_CAPACITY = 1 << 4;
    private static final int MAXIMUM_CAPACITY  = 1 << 30;
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;
    private Entry<K, V>[] hashTable;
    private int size;
    private int threshold;

    public MyHashMap() {
        this(DEFAULT_INITIAL_CAPACITY);
    }

    @SuppressWarnings("unchecked")
    public MyHashMap(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative");
        }
        int tableSize = tableSizeFor(capacity);
        this.hashTable = (Entry<K, V>[]) new Entry<?, ?>[tableSize];
        this.threshold = tableSize == MAXIMUM_CAPACITY ? Integer.MAX_VALUE : (int) (tableSize * DEFAULT_LOAD_FACTOR);
        this.size = 0;
    }

    private static class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private int tableSizeFor(int capacity) {
        int n = capacity - 1;
        n |= n >>> 1;
        n |= n >>> 2;
        n |= n >>> 4;
        n |= n >>> 8;
        n |= n >>> 16;
        return (n < 0) ? 1 : (n >= MAXIMUM_CAPACITY ) ? MAXIMUM_CAPACITY  : n + 1;
    }

    public int hash(K key) {
        int h;
        return (key == null) ? 0 : (h = key.hashCode()) ^ (h >>> 16);
    }

    private int getIndex(K key) {
        return hash(key) & (hashTable.length - 1);
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        int oldCapacity = hashTable.length;
        if(oldCapacity >= MAXIMUM_CAPACITY) {
            threshold = Integer.MAX_VALUE;
            return;
        }
        int newCapacity = oldCapacity << 1;
        Entry<K, V>[] oldTable = hashTable;
        hashTable = (Entry<K, V>[]) new Entry<?, ?>[newCapacity];
        for(Entry<K, V> node: oldTable) {
            while(node != null) {
                Entry<K, V> nextNode = node.next;
                int newIndex = getIndex(node.key);
                node.next = hashTable[newIndex];
                hashTable[newIndex] = node;
                node = nextNode;
            }
        }
        threshold = newCapacity == MAXIMUM_CAPACITY ? Integer.MAX_VALUE : (int) (newCapacity * DEFAULT_LOAD_FACTOR);
    }

    public void put(K key, V value) {
        int index = getIndex(key);
        Entry<K, V> node = hashTable[index];
        Entry<K, V> previousNode = null;
        while(node != null) {
            if(Objects.equals(node.key, key)) {
                node.value = value;
                return;
            }
            previousNode = node;
            node = node.next;
        }
        Entry<K, V> newEntry = new Entry<>(key, value);
        if(previousNode == null) {
            hashTable[index] = newEntry;
        }
        else{
            previousNode.next = newEntry;
        }
        size++;
        if(size > threshold) {
            resize();
        }
    }

    public V get(K key) {
        int index = getIndex(key);
        Entry<K, V> node = hashTable[index];
        while(node != null) {
            if(Objects.equals(node.key, key)) {
                return node.value;
            }
            node = node.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        int index = getIndex(key);
        Entry<K, V> node = hashTable[index];
        while(node != null) {
            if(Objects.equals(node.key, key)) {
                return true;
            }
            node = node.next;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return hashTable.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
