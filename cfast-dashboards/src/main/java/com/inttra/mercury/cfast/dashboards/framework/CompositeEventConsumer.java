package com.inttra.mercury.cfast.dashboards.framework;

public final class CompositeEventConsumer<T> implements EventConsumer<T> {
    private final EventConsumer<T> consumers[];

    public CompositeEventConsumer(EventConsumer<T>... consumers) {
        this.consumers = consumers;
    }

    @Override
    public void onAdd(T item) {
        for (EventConsumer<T> consumer : consumers) {
            consumer.onAdd(item);
        }
    }

    @Override
    public void onUpdate(T oldItem, T newItem) {
        for (EventConsumer<T> consumer : consumers) {
            consumer.onUpdate(oldItem, newItem);
        }
    }

    @Override
    public void onRemove(T removedItem) {
        for (EventConsumer<T> consumer : consumers) {
            consumer.onRemove(removedItem);
        }
    }
}
