package org.example.Cache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class LRUCache<K, V> {
    private final int capacity;
    private final Map<K, Node<K, V>> cache;
    private final Node<K, V> head, tail; // dummy nodes
    private final ReentrantLock lock = new ReentrantLock();

    // Doubly Linked List Node
    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> prev, next;
        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    public LRUCache(int capacity) {
        this.capacity = capacity;
        this.cache = new HashMap<>();
        // dummy head and tail
        head = new Node<>(null, null);
        tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }

    public V get(K key) {
        lock.lock();
        try {
            Node<K, V> node = cache.get(key);
            if (node == null) {
                return null; // cache miss
            }
            // move node to front (most recently used)
            remove(node);
            insertToFront(node);
            return node.value;
        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value) {
        lock.lock();
        try {
            Node<K, V> node = cache.get(key);
            if (node != null) {
                // update value and move to front
                node.value = value;
                remove(node);
                insertToFront(node);
            } else {
                if (cache.size() == capacity) {
                    // evict least recently used (node before tail)
                    Node<K, V> lru = tail.prev;
                    remove(lru);
                    cache.remove(lru.key);
                }
                Node<K, V> newNode = new Node<>(key, value);
                cache.put(key, newNode);
                insertToFront(newNode);
            }
        } finally {
            lock.unlock();
        }
    }

    // Doubly Linked List helpers
    private void remove(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void insertToFront(Node<K, V> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    // For debugging
    public void printCache() {
        lock.lock();
        try {
            Node<K, V> curr = head.next;
            while (curr != tail) {
                System.out.print(curr.key + ":" + curr.value + " -> ");
                curr = curr.next;
            }
            System.out.println("NULL");
        } finally {
            lock.unlock();
        }
    }
}
