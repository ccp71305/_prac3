package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.inttra.mercury.cfast.dashboards.core.StreamEventHandler;
import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import com.inttra.mercury.cfast.dashboards.framework.AuditRemovePredicate;
import com.inttra.mercury.cfast.dashboards.framework.AuditUpdatePredicate;
import com.inttra.mercury.cfast.dashboards.framework.ConditionalFlatView;
import com.inttra.mercury.cfast.dashboards.framework.Store;

public class AllocationEventHandler extends ConditionalFlatView<String, LightAllocation> implements StreamEventHandler {

    public AllocationEventHandler(Store<String, LightAllocation> store) {
        super(store, new AuditUpdatePredicate(), new AuditRemovePredicate());
    }

    public void handleEvent(BaseStreamEvent event) {
        StreamEventType type = event.getType();
        switch (type) {
            case ALLOCATION_ADDED:
                add(((AllocationAddedEvent) event).getItem());
                break;
            case ALLOCATION_UPDATED:
                AllocationUpdatedEvent realEvent = (AllocationUpdatedEvent) event;
                remove(realEvent.getOldItem());
                update(realEvent.getNewItem());
                break;
            case ALLOCATION_REMOVED:
                remove(((AllocationRemovedEvent) event).getItem());
                break;
            default: break;
        }
    }
}
