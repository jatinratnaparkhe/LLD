package notes.lld.problem.hashmap;

import java.util.Objects;

public class MyHashMap<K, V> {
    private static final int DEFAULT_INITIAL_CAPACITY = 1 << 4;
    private static final int MAXIMUM_CAPACITY  = 1 << 30;
    private Entry<K, V>[] hashTable;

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

    public void put(K key, V value) {
        int index = getIndex(key);
        Entry<K, V> node = hashTable[index];
        if(node == null) {
            hashTable[index] = new Entry<>(key, value);
            return;
        }
        Entry<K, V> previousNode = null;
        while(node != null) {
            if(Objects.equals(node.key, key)) {
                node.value = value;
                return;
            }
            previousNode = node;
            node = node.next;
        }
        previousNode.next = new Entry<>(key, value);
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
}
