package com.inttra.mercury.cfast.dashboards.core.contract;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.Value;

@Value
public class ContractRemovedEvent implements BaseStreamEvent {
    private final LightContract item;

    @Override
    public StreamEventType getType() {
        return StreamEventType.CONTRACT_REMOVED;
    }
}
