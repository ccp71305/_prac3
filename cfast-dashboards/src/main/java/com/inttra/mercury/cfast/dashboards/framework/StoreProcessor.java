package com.inttra.mercury.cfast.dashboards.framework;

import java.util.Optional;

public class StoreProcessor<K, T extends HasKey<K>> implements ObservableStore<T>, Subscriber<T> {
    protected final Store<K, T> store;
    private Subscriber<T> subscriber;

    public StoreProcessor(Store<K, T> store) {
        this.store = store;
    }

    @Override
    public void add(T item) {
        Optional<T> existingItem = store.getItem(item.getKey());
        if (existingItem.isPresent()) {
            update(item);
        } else {
            store.putItem(item);
            notifyAddition(item);
        }
    }

    @Override
    public void update(T item) {
        Optional<T> existingItem = store.getItem(item.getKey());
        if (existingItem.isPresent()) {
            store.putItem(item);
            T oldItem = existingItem.get();
            notifyUpdate(oldItem, item);
        }
    }

    @Override
    public void remove(T item) {
        Optional<T> existingItem = store.getItem(item.getKey());
        if (existingItem.isPresent()) {
            store.removeItem(item.getKey());
            T removedItem = existingItem.get();
            notifyRemoval(removedItem);
        }
    }

    private void notifyAddition(T item) {
        if (subscriber != null) {
            subscriber.onAdd(item);
        }
    }

    void notifyUpdate(T oldItem, T item) {
        if (subscriber != null) {
            subscriber.onUpdate(oldItem, item);
        }
    }

    void notifyRemoval(T removedItem) {
        if (subscriber != null) {
            subscriber.onRemove(removedItem);
        }
    }

    @Override
    public void subscribe(Subscriber<T> subscriber) {
        this.subscriber = subscriber;
    }

    @Override
    public void onAdd(T item) {
        add(item);
    }

    @Override
    public void onUpdate(T oldItem, T newItem) {
        remove(oldItem);
        add(newItem);
    }

    @Override
    public void onRemove(T removedItem) {
        remove(removedItem);
    }
}
