package com.inttra.mercury.cfast.dashboards.core.supply;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;
import com.inttra.mercury.cfast.ddbmodel.Supply;

@Singleton
public class SupplyToReactorStreamer implements Subscriber<Supply> {
    private final Reactor reactor;
    private final SupplyLightener converter;

    @Inject
    public SupplyToReactorStreamer(Reactor reactor, SupplyLightener converter) {
        this.reactor = reactor;
        this.converter = converter;
    }

    @Override
    public void onAdd(Supply item) {
        LightSupply lightSupply = converter.apply(item);
        reactor.pushEvent(new SupplyAddedEvent(lightSupply));
    }

    @Override
    public void onUpdate(Supply oldItem, Supply newItem) {
        LightSupply oldLightSupply = converter.apply(oldItem);
        LightSupply newLightSupply = converter.apply(newItem);
        reactor.pushEvent(new SupplyUpdatedEvent(oldLightSupply, newLightSupply));
    }

    @Override
    public void onRemove(Supply removedItem) {
        LightSupply lightSupply = converter.apply(removedItem);
        reactor.pushEvent(new SupplyRemovedEvent(lightSupply));
    }
}
