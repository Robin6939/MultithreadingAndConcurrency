package org.example.SystemCoding2;

import java.util.HashMap;
import java.util.Map;

public class LRUCacheLowLevelPrimitives<K, V> {
    Map<K, V> cache;
    int capacity;


    public static class Node<K> {
        Node<K> before;
        Node<K> after;
        K key;
        Node(K key) {
            this.key = key;
            before = null;
            after = null;
        }
    }

    Node<K> head;
    Node<K> tail;
    Map<K, Node<K>> lru;

    LRUCacheLowLevelPrimitives(int capacity) {
        cache = new HashMap<>();
        lru = new HashMap<>();
        this.capacity = capacity;
    }

    void insert(K key, V value) { //Duplicates not accounted for
        synchronized (this) {
            if (capacity == cache.size()) {
                K keyToRemove = tail.key;
                cache.remove(keyToRemove);
                updateDeleteInLinkedList(keyToRemove);
            }
            cache.put(key, value);
            updateInsertInLinkedList(key);
        }
    }

    void updateDeleteInLinkedList(K key) {
        lru.remove(key);
        if(tail!=head) {
            tail.after.before = null;
            tail = tail.after;
        }
        else {
            tail = null;
            head = null;
        }
    }

    void updateInsertInLinkedList(K key) {
        Node<K> node = new Node<>(key);
        lru.put(key, node);
        if(head!=null) {
            node.before = head;
            head.after = node;
            head = node;
        } else {
            head = node;
            tail = node;
        }
    }

    void updateGetInLinkedList(K key) {
        if(head.key == key)
            return;
        Node<K> node = lru.get(key);
        node.before.after = node.after;
        node.after.before = node.before;
        head.after = node;
        node.before = head;
        head = node;
    }

    V get(K key)  {
        synchronized (this) {
            updateGetInLinkedList(key);
        }
        return cache.get(key);
    }
}
