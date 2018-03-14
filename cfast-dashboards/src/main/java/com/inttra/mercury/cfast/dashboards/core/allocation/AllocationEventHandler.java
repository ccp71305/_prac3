package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.inttra.mercury.cfast.dashboards.core.StreamEventHandler;
import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import com.inttra.mercury.cfast.dashboards.framework.AuditRemovePredicate;
import com.inttra.mercury.cfast.dashboards.framework.AuditUpdatePredicate;
import com.inttra.mercury.cfast.dashboards.framework.ConditionalFlatView;
import com.inttra.mercury.cfast.dashboards.framework.Pipe;
import com.inttra.mercury.cfast.dashboards.framework.Store;

import java.util.function.Function;

public class AllocationEventHandler extends ConditionalFlatView<String, LightAllocation> implements StreamEventHandler {
    private final Pipe<LightAllocation, LightAllocation> pipe;
    public AllocationEventHandler(Store<String, LightAllocation> store) {
        super(store, new AuditUpdatePredicate(), new AuditRemovePredicate());
        pipe = new Pipe<>(Function.identity(), this);
    }

    public void handleEvent(BaseStreamEvent event) {
        StreamEventType type = event.getType();
        switch (type) {
            case ALLOCATION_ADDED:
                pipe.onAdd(((AllocationAddedEvent) event).getItem());
                break;
            case ALLOCATION_UPDATED:
                AllocationUpdatedEvent realEvent = (AllocationUpdatedEvent) event;
                pipe.onUpdate(realEvent.getOldItem(), realEvent.getNewItem());
                break;
            case ALLOCATION_REMOVED:
                pipe.onRemove(((AllocationRemovedEvent) event).getItem());
                break;
            default: break;
        }
    }
}
