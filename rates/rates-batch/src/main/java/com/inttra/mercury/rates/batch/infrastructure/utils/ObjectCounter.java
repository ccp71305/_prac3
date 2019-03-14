package com.inttra.mercury.rates.batch.infrastructure.utils;

import java.util.HashMap;

public class ObjectCounter<T> {
    private final HashMap<T, Integer> countByObject = new HashMap<>();

    public void register(T object) {
        countByObject.compute(object, (key, count) -> count != null ? count + 1 : 1);
    }

    public boolean duplicates() {
        return countByObject.values().stream().anyMatch(count -> count > 1);
    }

    public int count() {
        return countByObject.values().stream().mapToInt(i -> i).sum();
    }
}