package com.inttra.mercury.cfast.dashboards.framework;

import java.util.function.Function;

public class ConvertingSubscriber<FROM, TO extends HasKey> implements Subscriber<FROM> {
    private final Function<FROM, TO> converter;
    private final Subscriber<TO> subscriber;

    public ConvertingSubscriber(Function<FROM, TO> converter, Subscriber<TO> subscriber) {
        this.converter = converter;
        this.subscriber = subscriber;
    }

    @Override
    public void onAdd(FROM item) {
        final TO convertedItem = converter.apply(item);
        subscriber.onAdd(convertedItem);
    }

    @Override
    public void onUpdate(FROM oldItem, FROM newItem) {
        final TO convertedNewItem = converter.apply(newItem);
        final TO convertedOldItem = converter.apply(oldItem);
        subscriber.onUpdate(convertedOldItem, convertedNewItem);
    }

    @Override
    public void onRemove(FROM removedItem) {
        final TO convertedItem = converter.apply(removedItem);
        subscriber.onRemove(convertedItem);
    }
}
