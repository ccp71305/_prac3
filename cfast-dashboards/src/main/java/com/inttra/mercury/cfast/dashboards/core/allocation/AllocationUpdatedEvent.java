package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.Value;

@Value
public class AllocationUpdatedEvent implements BaseStreamEvent {
    private final LightAllocation oldItem;
    private final LightAllocation newItem;

    @Override
    public StreamEventType getType() {
        return StreamEventType.ALLOCATION_UPDATED;
    }
}
