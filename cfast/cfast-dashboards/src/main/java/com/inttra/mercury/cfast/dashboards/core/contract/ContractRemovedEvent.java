package com.inttra.mercury.cfast.dashboards.core.contract;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractRemovedEvent implements BaseStreamEvent {
    private LightContract item;

    @Override
    public StreamEventType getType() {
        return StreamEventType.CONTRACT_REMOVED;
    }
}
