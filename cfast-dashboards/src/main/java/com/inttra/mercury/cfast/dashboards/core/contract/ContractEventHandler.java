package com.inttra.mercury.cfast.dashboards.core.contract;

import com.inttra.mercury.cfast.dashboards.core.StreamEventHandler;
import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;

public class ContractEventHandler implements StreamEventHandler {
    private final Subscriber<LightContract> subscriber;

    public ContractEventHandler(Subscriber<LightContract> subscriber) {
        this.subscriber = subscriber;
    }

    public void handleEvent(BaseStreamEvent event) {
        StreamEventType type = event.getType();
        switch (type) {
            case CONTRACT_ADDED:
                subscriber.onAdd(((ContractAddedEvent) event).getItem());
                break;
            case CONTRACT_UPDATED:
                ContractUpdatedEvent realEvent = (ContractUpdatedEvent) event;
                subscriber.onUpdate(realEvent.getOldItem(), realEvent.getNewItem());
                break;
            case CONTRACT_REMOVED:
                subscriber.onRemove(((ContractRemovedEvent) event).getItem());
                break;
            default: break;
        }
    }

}
