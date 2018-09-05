package com.inttra.mercury.cfast.dashboards.store;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import com.inttra.mercury.cfast.dashboards.framework.Store;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class HashMapStore<K, V extends HasKey<K>> implements Store<K, V> {
    protected final ConcurrentHashMap<K, V> map = new ConcurrentHashMap<>();
    @Override
    public void putItem(V item) {
        map.put(item.getKey(), item);
    }

    @Override
    public Optional<V> getItem(K key) {
        V item = map.get(key);
        return item == null ? Optional.empty() : Optional.of(item);
    }

    @Override
    public void removeItem(K key) {
        map.remove(key);
    }

    @Override
    public List<V> query(Predicate<V> predicate) {
        return map.values().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }
}
