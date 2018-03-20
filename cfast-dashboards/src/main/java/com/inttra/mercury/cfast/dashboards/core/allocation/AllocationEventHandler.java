package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.inttra.mercury.cfast.dashboards.core.StreamEventHandler;
import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;

public class AllocationEventHandler implements StreamEventHandler {
    private final Subscriber<LightAllocation> subscriber;
    public AllocationEventHandler(Subscriber<LightAllocation> subscriber) {
        this.subscriber = subscriber;
    }

    public void handleEvent(BaseStreamEvent event) {
        StreamEventType type = event.getType();
        switch (type) {
            case ALLOCATION_ADDED:
                subscriber.onAdd(((AllocationAddedEvent) event).getItem());
                break;
            case ALLOCATION_UPDATED:
                AllocationUpdatedEvent realEvent = (AllocationUpdatedEvent) event;
                subscriber.onUpdate(realEvent.getOldItem(), realEvent.getNewItem());
                break;
            case ALLOCATION_REMOVED:
                subscriber.onRemove(((AllocationRemovedEvent) event).getItem());
                break;
            default: break;
        }
    }
}
