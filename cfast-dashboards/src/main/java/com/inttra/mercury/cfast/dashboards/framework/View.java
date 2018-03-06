package com.inttra.mercury.cfast.dashboards.framework;

/**
 * View is a wrapper on store which notifies event consumer
 * about any changes in store state.
 *
 * @param <T> - type of item stored.
 */
public interface View<T extends HasKey> extends EventSupplier<T> {
    void add(T item);

    void update(T item);

    void remove(T item);
}
