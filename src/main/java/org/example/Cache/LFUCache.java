package org.example.Cache;

import java.util.concurrent.ConcurrentHashMap;

public class LFUCache<K, V> {
    final ConcurrentHashMap<K, V> cache;
    final ConcurrentHashMap<K, Integer> counts;
    int capacity;

    LFUCache(int capacity) {
        this.counts = new ConcurrentHashMap<>();
        this.capacity = capacity;
        this.cache = new ConcurrentHashMap<>();
    }

    void evictEntries() {
        K leastUsedKey = null;
        int min  = Integer.MAX_VALUE;
        for(K key : counts.keySet()) {
            int count = counts.get(key);
            if(count < min) {
                min = count;
                leastUsedKey = key;
            }
        }
        cache.remove(leastUsedKey);
    }

    public V get(K key) {
        synchronized (cache) {
            if(cache.containsKey(key)) {
                counts.put(key, counts.getOrDefault(key, 0) + 1);
                return cache.get(key);
            }
        }
        System.out.println("Key not present");
        return null;
    }

    public void put(K key, V value) {
        synchronized (cache) {
            try {
                while (true) {
                    if (cache.size() < capacity) {
                        cache.put(key, value);
                        break;
                    } else {
                        evictEntries();
                        Thread.sleep(10);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Thread interrupted while waiting");
            }
        }
    }
}
