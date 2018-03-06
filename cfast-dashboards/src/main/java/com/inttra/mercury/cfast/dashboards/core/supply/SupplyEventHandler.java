package com.inttra.mercury.cfast.dashboards.core.supply;

import com.inttra.mercury.cfast.dashboards.core.StreamEventHandler;
import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import com.inttra.mercury.cfast.dashboards.framework.ConditionalFlatView;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.framework.VersionRemovePredicate;
import com.inttra.mercury.cfast.dashboards.framework.VersionUpdatePredicate;

public class SupplyEventHandler extends ConditionalFlatView<String, LightSupply> implements StreamEventHandler {

    public SupplyEventHandler(Store<String, LightSupply> store) {
        super(store, new VersionUpdatePredicate<>(), new VersionRemovePredicate<>());
    }

    public void handleEvent(BaseStreamEvent event) {
        StreamEventType type = event.getType();
        switch (type) {
            case SUPPLY_ADDED:
                add(((SupplyAddedEvent) event).getItem());
                break;
            case SUPPLY_UPDATED:
                SupplyUpdatedEvent realEvent = (SupplyUpdatedEvent) event;
                remove(realEvent.getOldItem());
                update(realEvent.getNewItem());
                break;
            case SUPPLY_REMOVED:
                remove(((SupplyRemovedEvent) event).getItem());
                break;
            default:
                break;
        }
    }
}
