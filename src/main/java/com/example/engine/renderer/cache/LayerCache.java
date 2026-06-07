package com.example.engine.renderer.cache;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class LayerCache<T> {

    private final Map<String, T> entries = new HashMap<>();

    public void put(String key, T value) {
        entries.put(key, value);
    }

    public Optional<T> get(String key) {
        return Optional.ofNullable(entries.get(key));
    }

    public T require(String key) {
        T value = entries.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing cache entry: " + key);
        }
        return value;
    }

    public void clear() {
        entries.clear();
    }
}
