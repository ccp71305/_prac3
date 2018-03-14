package com.inttra.mercury.cfast.dashboards.core.supply;

import com.inttra.mercury.cfast.dashboards.core.StreamEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import com.inttra.mercury.cfast.dashboards.framework.ConditionalFlatView;
import com.inttra.mercury.cfast.dashboards.framework.Pipe;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.framework.VersionRemovePredicate;
import com.inttra.mercury.cfast.dashboards.framework.VersionUpdatePredicate;

import java.util.function.Function;

public class SupplyEventHandler extends ConditionalFlatView<String, LightSupply> implements StreamEventHandler {
    private final Pipe<LightSupply, LightSupply> pipe;
    public SupplyEventHandler(Store<String, LightSupply> store) {
        super(store, new VersionUpdatePredicate<>(), new VersionRemovePredicate<>());
        pipe = new Pipe<>(Function.identity(), this);
    }

    public void handleEvent(BaseStreamEvent event) {
        StreamEventType type = event.getType();
        switch (type) {
            case SUPPLY_ADDED:
                pipe.onAdd(((SupplyAddedEvent) event).getItem());
                break;
            case SUPPLY_UPDATED:
                SupplyUpdatedEvent realEvent = (SupplyUpdatedEvent) event;
                pipe.onUpdate(realEvent.getOldItem(), realEvent.getNewItem());
                break;
            case SUPPLY_REMOVED:
                pipe.onRemove(((SupplyRemovedEvent) event).getItem());
                break;
            default:
                break;
        }
    }
}
