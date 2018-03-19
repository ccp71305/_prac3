package com.inttra.mercury.cfast.dashboards.carrier.predicate;

import com.inttra.mercury.cfast.ddbmodel.Versioned;

import java.util.Objects;
import java.util.function.BiPredicate;

public class VersionRemovePredicate<T extends Versioned> implements BiPredicate<T, T> {

    @Override
    public boolean test(T oldItem, T newItem) {
        return Objects.equals(oldItem.getVersion(), newItem.getVersion());
    }
}
