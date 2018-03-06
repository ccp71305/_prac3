package com.inttra.mercury.cfast.dashboards.framework;

import java.util.function.Predicate;

public class FilteringPipe<FROM extends HasKey, TO extends HasKey> implements EventConsumer<FROM> {
    private final Pipe<FROM, TO> pipe;
    private final Predicate<FROM> predicate;

    public FilteringPipe(Pipe<FROM, TO> pipe, Predicate<FROM> predicate) {
        this.pipe = pipe;
        this.predicate = predicate;
    }

    @Override
    public void onAdd(FROM item) {
        if (predicate.test(item)) {
            pipe.onAdd(item);
        }
    }

    @Override
    public void onUpdate(FROM oldItem, FROM newItem) {
        if (predicate.test(newItem)) {
            pipe.onUpdate(oldItem, newItem);
        }
    }

    @Override
    public void onRemove(FROM removedItem) {
        if (predicate.test(removedItem)) {
            pipe.onRemove(removedItem);
        }
    }
}
