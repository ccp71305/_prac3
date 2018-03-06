package com.inttra.mercury.cfast.dashboards.framework;

import java.util.function.Function;

public class Pipe<FROM, TO extends HasKey> implements EventConsumer<FROM> {
    private final Function<FROM, TO> converter;
    private final View<TO> destinationView;

    public Pipe(Function<FROM, TO> converter, View<TO> destinationView) {
        this.converter = converter;
        this.destinationView = destinationView;
    }

    @Override
    public void onAdd(FROM item) {
        final TO convertedItem = converter.apply(item);
        destinationView.add(convertedItem);
    }

    @Override
    public void onUpdate(FROM oldItem, FROM newItem) {
        final TO convertedNewItem = converter.apply(newItem);
        final TO convertedOldItem = converter.apply(oldItem);
        destinationView.remove(convertedOldItem);
        destinationView.add(convertedNewItem);
    }

    @Override
    public void onRemove(FROM removedItem) {
        final TO convertedItem = converter.apply(removedItem);
        destinationView.remove(convertedItem);
    }
}
