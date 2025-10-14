// author: Prashant Karki
// CS242 - Fall 2025

package tictactoe;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.ConcurrentModificationException;

// chained hashmap implemention of ADT Map
public class ULHashMap<K, V> implements Cloneable, Iterable<ULHashMap.Mapping<K, V>> {

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> next;

        Node(K key, V value, Node<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node<K, V>[] table;
    private int size;
    private int modCount; // for concurrent modification detection

    // default ctor for the ULHashMap
    public ULHashMap() {
        table = (Node<K, V>[]) new Node[31];
        size = 0;
        modCount = 0;
    }

    // creates a map with room for at least expectedSize entries
    public ULHashMap(int expectedSize) {
        int capacity = nextPrime(expectedSize);
        table = (Node<K, V>[]) new Node[capacity];
        size = 0;
        modCount = 0;
    }

    // retrurns shallow copy of this map
    @Override
    public ULHashMap<K, V> clone() {
        ULHashMap<K, V> cloned = new ULHashMap<>();
        cloned.table = (Node<K, V>[]) new Node[table.length];
        cloned.size = this.size;
        cloned.modCount = 0; // Reset modification count for new map

        // Copy each chain
        for (int i = 0; i < table.length; i++) {
            if (table[i] != null) {
                cloned.table[i] = copyChain(table[i]);
            }
        }

        return cloned;
    }

    // helper method to copy a chain of nodes
    private Node<K, V> copyChain(Node<K, V> head) {
        Node<K, V> newHead = null;

        if (head != null) {
            newHead = new Node<>(head.key, head.value, null);
            Node<K, V> current = head.next;
            Node<K, V> newCurrent = newHead;

            while (current != null) {
                newCurrent.next = new Node<>(current.key, current.value, null);
                newCurrent = newCurrent.next;
                current = current.next;
            }
        }

        return newHead;
    }


    // ULHashMaps are equal if they have the same keys with the same values
    @Override
    public boolean equals(Object otherObject) {
        boolean result = false;

        if (this == otherObject) {
            result = true;
        } else if (otherObject != null && getClass() == otherObject.getClass()) {
            ULHashMap<K, V> otherMap = (ULHashMap<K, V>) otherObject;

            if (this.size == otherMap.size) {
                boolean allMatch = true;

                // Check all keys in this map exist in other map with same values
                for (int i = 0; i < table.length && allMatch; i++) {
                    Node<K, V> current = table[i];
                    while (current != null && allMatch) {
                        V otherValue = otherMap.lookup(current.key);
                        if (otherValue == null) {
                            if (!otherMap.containsKey(current.key)) {
                                allMatch = false;
                            }
                        } else if (!otherValue.equals(current.value)) {
                            allMatch = false;
                        }
                        current = current.next;
                    }
                }

                result = allMatch;
            }
        }

        return result;
    }

    // returns an iterator that will visit every key-value pair
    @Override
    public Iterator<Mapping<K, V>> iterator() {
        return new HashMapIterator();
    }

    // iterator implementatiom for the HashMap
    private class HashMapIterator implements Iterator<Mapping<K, V>> {
        private int currentBucket;
        private Node<K, V> currentNode;
        private int expectedModCount;

        HashMapIterator() {
            currentBucket = 0;
            currentNode = null;
            expectedModCount = modCount;
            advanceToNextNode();
        }

        // move to the next null node
        private void advanceToNextNode() {
            // If current node has a next, move to it
            if (currentNode != null && currentNode.next != null) {
                currentNode = currentNode.next;
            } else {
                // find next non-empty bucket
                currentNode = null;
                while (currentBucket < table.length && currentNode == null) {
                    currentNode = table[currentBucket];
                    currentBucket++;
                }
            }
        }

        @Override
        public boolean hasNext() {
            if (expectedModCount != modCount) {
                throw new ConcurrentModificationException();
            }
            return currentNode != null;
        }

        @Override
        public Mapping<K, V> next() {
            Mapping<K, V> result = null;

            if (expectedModCount != modCount) {
                throw new ConcurrentModificationException();
            }

            if (currentNode == null) {
                throw new NoSuchElementException();
            }

            result = new Mapping<>(currentNode.key, currentNode.value);
            advanceToNextNode();

            return result;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    // insert the key-value pair
    public void insert(K key, V value) throws DuplicateKeyException {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }

        if (containsKey(key)) {
            throw new DuplicateKeyException("Key already exists: " + key);
        }

        // Check load factor and resize if necessary
        if ((size + 1) > table.length) {
            resize();
        }

        // Insert the key-value pair
        int index = getIndex(key);
        table[index] = new Node<>(key, value, table[index]);
        size++;
        modCount++;
    }

    // overwrites the value stored at key with value
    public void put(K key, V value) {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }

        int index = getIndex(key);
        Node<K, V> current = table[index];
        boolean found = false;

        // Search for existing key
        while (current != null && !found) {
            if (current.key.equals(key)) {
                current.value = value;
                found = true;
            } else {
                current = current.next;
            }
        }

        // If key not found, insert it
        if (!found) {
            // Check load factor and resize if necessary
            if ((size + 1) > table.length) {
                resize();
                index = getIndex(key); // Recalculate index after resize
            }

            table[index] = new Node<>(key, value, table[index]);
            size++;
            modCount++;
        }
    }

    // returns the value associated with key
    public V lookup(K key) {
        V result = null;

        if (key != null) {
            int index = getIndex(key);
            Node<K, V> current = table[index];
            boolean found = false;

            while (current != null && !found) {
                if (current.key.equals(key)) {
                    result = current.value;
                    found = true;
                } else {
                    current = current.next;
                }
            }
        }

        return result;
    }

    // returns true if this map contains the key
    public boolean containsKey(K key) {
        boolean found = false;

        if (key != null) {
            int index = getIndex(key);
            Node<K, V> current = table[index];

            while (current != null && !found) {
                if (current.key.equals(key)) {
                    found = true;
                } else {
                    current = current.next;
                }
            }
        }

        return found;
    }

    // removes the key and the values assocaited with it, from the map
    public void erase(K key) {
        if (key != null) {
            int index = getIndex(key);
            Node<K, V> current = table[index];
            Node<K, V> previous = null;
            boolean found = false;

            while (current != null && !found) {
                if (current.key.equals(key)) {
                    if (previous == null) {
                        table[index] = current.next;
                    } else {
                        previous.next = current.next;
                    }
                    size--;
                    modCount++;
                    found = true;
                } else {
                    previous = current;
                    current = current.next;
                }
            }
        }
    }

    // clears the map
    public void clear() {
        table = (Node<K, V>[]) new Node[table.length];
        size = 0;
        modCount++;
    }

    public int size() {
        return size;
    }

    public boolean empty() {
        return size == 0;
    }

    public int tableSize() {
        return table.length;
    }


    //    gets the bucket index for a key
    private int getIndex(K key) {
        int hashCode = key.hashCode();
        int index = hashCode % table.length;
        if (index < 0) {
            index += table.length;
        }
        return index;
    }

    // Resizes the hash table to maintain load factor.
    private void resize() {
        int newCapacity = nextPrime(table.length * 2);
        Node<K, V>[] oldTable = table;
        table = (Node<K, V>[]) new Node[newCapacity];
        size = 0;

        // Rehash all entries
        for (int i = 0; i < oldTable.length; i++) {
            Node<K, V> current = oldTable[i];
            while (current != null) {
                int index = getIndex(current.key);
                table[index] = new Node<>(current.key, current.value, table[index]);
                size++;
                current = current.next;
            }
        }
    }

    // finds next prime greater or equal to the value of n
    private int nextPrime(int n) {
        int candidate = n;
        boolean found = false;

        while (!found) {
            if (isPrime(candidate)) {
                found = true;
            } else {
                candidate++;
            }
        }

        return candidate;
    }

    private boolean isPrime(int n) {
        boolean prime = true;

        if (n < 2) {
            prime = false;
        } else if (n == 2) {
            prime = true;
        } else if (n % 2 == 0) {
            prime = false;
        } else {
            int divisor = 3;
            while (divisor * divisor <= n && prime) {
                if (n % divisor == 0) {
                    prime = false;
                } else {
                    divisor += 2;
                }
            }
        }

        return prime;
    }

    // class stores key-value for a map
    public static class Mapping<K, V> {
        private K key;
        private V value;

        // ctor for mapping
        public Mapping(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public K getKey() {
            return key;
        }

        public V getValue() {
            return value;
        }
    }
}
