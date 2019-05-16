package com.inttra.mercury.cfast.dashboards.core.contract;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractUpdatedEvent implements BaseStreamEvent {
    private LightContract oldItem;
    private LightContract newItem;

    @Override
    public StreamEventType getType() {
        return StreamEventType.CONTRACT_UPDATED;
    }
}
