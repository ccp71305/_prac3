package com.inttra.mercury.cfast.dashboards.framework;

/**
 * ObservableStore is a wrapper on store which notifies event consumer
 * about any changes in store state.
 *
 * @param <T> - type of item stored.
 */
public interface ObservableStore<T extends HasKey> extends Publisher<T> {
    void add(T item);

    void update(T item);

    void remove(T item);
}
