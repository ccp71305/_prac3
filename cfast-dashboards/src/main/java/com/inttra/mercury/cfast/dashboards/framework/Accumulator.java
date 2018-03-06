package com.inttra.mercury.cfast.dashboards.framework;

/**
 * Intended to accumulate values in aggregate.
 * e.g. newSum = existingItem.sum + newItem.sum
 *
 * @param <T> - store item type
 */
public interface Accumulator<T> {

    /**
     *
     * @param existingItem - aggregate existing in store
     * @param newItem - incoming aggregate to accumulate
     * @return never null
     */
    T accumulate(T existingItem, T newItem);
}
