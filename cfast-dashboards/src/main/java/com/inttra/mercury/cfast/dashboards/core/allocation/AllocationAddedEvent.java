package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.Value;

@Value
public class AllocationAddedEvent implements BaseStreamEvent {
    private final LightAllocation item;

    @Override
    public StreamEventType getType() {
        return StreamEventType.ALLOCATION_ADDED;
    }
}
