package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AllocationUpdatedEvent implements BaseStreamEvent {
    private LightAllocation oldItem;
    private LightAllocation newItem;

    @Override
    public StreamEventType getType() {
        return StreamEventType.ALLOCATION_UPDATED;
    }
}
