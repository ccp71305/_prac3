package com.inttra.mercury.cfast.dashboards.framework;

public interface EventSupplier<T> {

    void streamEventsTo(EventConsumer<T> listener);
}
