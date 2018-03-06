package com.inttra.mercury.cfast.dashboards.framework;

import java.util.Optional;

/**
 * Intended to handle removal of aggregate returning new aggregate or empty.
 * For keeping sum correct reduce should return subtracted values:
 * e.g newSum = oldItem.sum - item.sum
 *
 * If aggregate has no more sense ofter calculation - empty should be returned.
 * e.g. expression: existingItem.sum - itemToRemove.sum
 *      is equal zero and there is no useful info anymore.
 *
 * If empty is returned then aggregate will be removed.
 *
 * @param <T> - store item type.
 */
public interface Reducer<T> {

    /**
     *
     * @param existingItem - aggregate that exists in store
     * @param itemToRemove - aggregate to remove
     * @return empty or new aggregate
     */
    Optional<T> reduce(T existingItem, T itemToRemove);
}
