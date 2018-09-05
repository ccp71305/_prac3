package com.inttra.mercury.cfast.dashboards.core.supply;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.Value;

@Value
public class SupplyUpdatedEvent implements BaseStreamEvent {
    private final LightSupply oldItem;
    private final LightSupply newItem;

    @Override
    public StreamEventType getType() {
        return StreamEventType.SUPPLY_UPDATED;
    }
}
