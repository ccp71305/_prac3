package com.inttra.mercury.cfast.dashboards.framework;

public interface Subscriber<T> {
    void onAdd(T item);

    void onUpdate(T oldItem, T newItem);

    void onRemove(T removedItem);
}
