package com.inttra.mercury.cfast.dashboards.framework;

public interface Publisher<T> {

    void subscribe(Subscriber<T> subscriber);
}
