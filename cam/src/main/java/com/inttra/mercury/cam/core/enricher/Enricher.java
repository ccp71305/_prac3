package com.inttra.mercury.cam.core.enricher;

import java.util.List;

public interface Enricher<T> {

    void enrich(T bean);

    default void enrich(List<T> beans) {
        if (beans != null) {
            beans.forEach(this::enrich);
        }
    }
}
