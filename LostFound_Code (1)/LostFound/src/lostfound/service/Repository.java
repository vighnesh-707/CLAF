package lostfound.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// A generic class with two type parameters: K = key, V = value
public class Repository<K, V> {
    private final Map<K, V> data = new LinkedHashMap<>();

    public void save(K key, V value) {
        data.put(key, value);
    }

    public V find(K key) {
        return data.get(key);
    }

    public List<V> findAll() {
        return new ArrayList<>(data.values());
    }
}
