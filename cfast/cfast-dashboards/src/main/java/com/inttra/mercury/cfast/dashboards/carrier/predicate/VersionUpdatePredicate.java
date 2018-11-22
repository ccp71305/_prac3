package com.inttra.mercury.cfast.dashboards.carrier.predicate;

import com.inttra.mercury.cfast.ddbmodel.Versioned;

import java.util.function.BiPredicate;

public class VersionUpdatePredicate<T extends Versioned> implements BiPredicate<T, T> {
    @Override
    public boolean test(T oldItem, T newItem) {
        final int oldVersion = oldItem.getVersion() == null ? 0 : oldItem.getVersion();
        final int newVersion = newItem.getVersion() == null ? 0 : newItem.getVersion();
        return oldVersion < newVersion;
    }
}
