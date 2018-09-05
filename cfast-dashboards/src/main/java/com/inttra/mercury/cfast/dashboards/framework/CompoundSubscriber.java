package com.inttra.mercury.cfast.dashboards.framework;

import java.util.List;

public class CompoundSubscriber<T> implements Subscriber<T> {
    private final List<Subscriber<T>> subscribers;

    public CompoundSubscriber(List<Subscriber<T>> subscribers) {
        this.subscribers = subscribers;
    }

    @Override
    public void onAdd(T item) {
        subscribers.forEach(subscriber -> subscriber.onAdd(item));
    }

    @Override
    public void onUpdate(T oldItem, T newItem) {
        subscribers.forEach(subscriber -> subscriber.onUpdate(oldItem, newItem));
    }

    @Override
    public void onRemove(T removedItem) {
        subscribers.forEach(subscriber -> subscriber.onRemove(removedItem));
    }
}
