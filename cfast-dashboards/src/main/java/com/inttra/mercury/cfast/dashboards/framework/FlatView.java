package com.inttra.mercury.cfast.dashboards.framework;

import java.util.Optional;

public class FlatView<K, T extends HasKey<K>> implements View<T> {
    protected final Store<K, T> store;
    private EventConsumer<T> eventConsumer;

    public FlatView(Store<K, T> store) {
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

    protected void notifyRemoval(T removedItem) {
        if (eventConsumer != null) {
            eventConsumer.onRemove(removedItem);
        }
    }

    protected void notifyAddition(T item) {
        if (eventConsumer != null) {
            eventConsumer.onAdd(item);
        }
    }

    protected void notifyUpdate(T oldItem, T item) {
        if (eventConsumer != null) {
            eventConsumer.onUpdate(oldItem, item);
        }
    }

    @Override
    public void streamEventsTo(EventConsumer<T> listener) {
        eventConsumer = listener;
    }
}
