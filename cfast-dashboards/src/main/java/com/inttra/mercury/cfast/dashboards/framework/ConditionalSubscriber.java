package com.inttra.mercury.cfast.dashboards.framework;

import java.util.function.Predicate;

public class ConditionalSubscriber<FROM extends HasKey> implements Subscriber<FROM> {
    private final Subscriber<FROM> subscriber;
    private final Predicate<FROM> predicate;

    public ConditionalSubscriber(Subscriber<FROM> subscriber, Predicate<FROM> predicate) {
        this.subscriber = subscriber;
        this.predicate = predicate;
    }

    @Override
    public void onAdd(FROM item) {
        if (predicate.test(item)) {
            subscriber.onAdd(item);
        }
    }

    @Override
    public void onUpdate(FROM oldItem, FROM newItem) {
        if (predicate.test(newItem)) {
            subscriber.onUpdate(oldItem, newItem);
        }
    }

    @Override
    public void onRemove(FROM removedItem) {
        if (predicate.test(removedItem)) {
            subscriber.onRemove(removedItem);
        }
    }
}
