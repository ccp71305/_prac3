package com.inttra.mercury.cfast.dashboards.core;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;

public interface StreamEventHandler {
    void handleEvent(BaseStreamEvent event);
}
