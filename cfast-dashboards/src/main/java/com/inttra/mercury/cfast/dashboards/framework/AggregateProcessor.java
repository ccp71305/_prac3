package com.inttra.mercury.cfast.dashboards.framework;

import java.util.Optional;

public class AggregateProcessor<K, T extends HasKey<K>> extends StoreProcessor<K, T> {
    private final Accumulator<T> accumulator;
    private final Reducer<T> reducer;

    public AggregateProcessor(Store<K, T> store, Accumulator<T> accumulator, Reducer<T> reducer) {
        super(store);
        this.accumulator = accumulator;
        this.reducer = reducer;
    }

    public <P extends Accumulator<T> & Reducer<T>> AggregateProcessor(Store<K, T> store, P processor) {
        super(store);
        this.accumulator = processor;
        this.reducer = processor;
    }

    @Override
    public void update(T item) {
        Optional<T> existingItem = store.getItem(item.getKey());
        if (existingItem.isPresent()) {
            T oldItem = existingItem.get();
            T updatedItem = accumulator.accumulate(oldItem, item);
            store.putItem(updatedItem);
            notifyUpdate(oldItem, updatedItem);
        }
    }

    @Override
    public void remove(T item) {
        Optional<T> existingOpt = store.getItem(item.getKey());
        if (existingOpt.isPresent()) {
            final T oldItem = existingOpt.get();

            Optional<T> updatedItem = reducer.reduce(oldItem, item);
            if (updatedItem.isPresent()) {
                T newItem = updatedItem.get();
                store.putItem(newItem);
                notifyUpdate(oldItem, newItem);
            } else {
                store.removeItem(oldItem.getKey());
                notifyRemoval(oldItem);
            }
        }
    }
}
