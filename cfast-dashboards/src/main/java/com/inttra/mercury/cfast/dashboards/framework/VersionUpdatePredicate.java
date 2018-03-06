package com.inttra.mercury.cfast.dashboards.framework;

import com.inttra.mercury.cfast.ddbmodel.Versioned;

import java.util.function.BiPredicate;

public class VersionUpdatePredicate<T extends Versioned> implements BiPredicate<T, T> {
    @Override
    public boolean test(T oldItem, T newItem) {
        return oldItem.getVersion() != null && newItem.getVersion() != null
                && oldItem.getVersion() < newItem.getVersion();
    }
}
