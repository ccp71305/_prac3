package com.inttra.mercury.cfast.dashboards.core.supply;

import com.inttra.mercury.cfast.dashboards.core.StreamEventHandler;
import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;

public class SupplyEventHandler implements StreamEventHandler {
    private final Subscriber<LightSupply> subscriber;

    public SupplyEventHandler(Subscriber<LightSupply> subscriber) {
        this.subscriber = subscriber;
    }

    public void handleEvent(BaseStreamEvent event) {
        StreamEventType type = event.getType();
        switch (type) {
            case SUPPLY_ADDED:
                subscriber.onAdd(((SupplyAddedEvent) event).getItem());
                break;
            case SUPPLY_UPDATED:
                SupplyUpdatedEvent realEvent = (SupplyUpdatedEvent) event;
                subscriber.onUpdate(realEvent.getOldItem(), realEvent.getNewItem());
                break;
            case SUPPLY_REMOVED:
                subscriber.onRemove(((SupplyRemovedEvent) event).getItem());
                break;
            default:
                break;
        }
    }
}
