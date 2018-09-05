package com.inttra.mercury.cfast.dashboards.framework;

import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public class ConditionalStoreProcessor<K, T extends HasKey<K>> extends StoreProcessor<K, T> {
    private final Predicate<T> addPredicate;
    private final BiPredicate<T, T> updatePredicate;
    private final BiPredicate<T, T> removePredicate;

    public ConditionalStoreProcessor(Store<K, T> store, Predicate<T> addPredicate, BiPredicate<T, T> updatePredicate, BiPredicate<T, T> removePredicate) {
        super(store);
        this.addPredicate = addPredicate;
        this.updatePredicate = updatePredicate;
        this.removePredicate = removePredicate;
    }

    public ConditionalStoreProcessor(Store<K, T> store, BiPredicate<T, T> updatePredicate, BiPredicate<T, T> removePredicate) {
        super(store);
        this.addPredicate = (T item) -> true;
        this.updatePredicate = updatePredicate;
        this.removePredicate = removePredicate;
    }

    @Override
    public void add(T item) {
        if (addPredicate.test(item)) {
            super.add(item);
        }
    }

    @Override
    public void update(T item) {
        Optional<T> existingItem = store.getItem(item.getKey());
        if (existingItem.isPresent()) {
            T oldItem = existingItem.get();
            if (updatePredicate.test(oldItem, item)) {
                super.update(item);
            }
        }
    }

    @Override
    public void remove(T item) {
        Optional<T> existingItem = store.getItem(item.getKey());
        if (existingItem.isPresent()) {
            T oldItem = existingItem.get();
            if (removePredicate.test(oldItem, item)) {
                super.remove(item);
            }
        }
    }

    @Override
    public void onUpdate(T oldItem, T newItem) {
        if (updatePredicate.test(oldItem, newItem)) {
            super.onUpdate(oldItem, newItem);
        }
    }
}
