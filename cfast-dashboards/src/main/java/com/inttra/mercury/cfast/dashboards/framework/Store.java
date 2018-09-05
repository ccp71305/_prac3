package com.inttra.mercury.cfast.dashboards.framework;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface Store<K, T extends HasKey<K>> {

    void putItem(T item);

    Optional<T> getItem(K key);

    void removeItem(K key);

    List<T> query(Predicate<T> predicate);
}
