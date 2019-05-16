package com.inttra.mercury.cfast.dashboards.core.supply;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupplyUpdatedEvent implements BaseStreamEvent {
    private LightSupply oldItem;
    private LightSupply newItem;

    @Override
    public StreamEventType getType() {
        return StreamEventType.SUPPLY_UPDATED;
    }
}
