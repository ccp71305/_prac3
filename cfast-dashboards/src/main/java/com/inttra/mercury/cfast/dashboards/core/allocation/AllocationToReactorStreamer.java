package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.framework.EventConsumer;
import com.inttra.mercury.cfast.ddbmodel.Allocation;

@Singleton
public class AllocationToReactorStreamer implements EventConsumer<Allocation> {
    private final Reactor reactor;
    private final AllocationToLightAllocationConverter converter;

    @Inject
    public AllocationToReactorStreamer(Reactor reactor, AllocationToLightAllocationConverter converter) {
        this.reactor = reactor;
        this.converter = converter;
    }

    @Override
    public void onAdd(Allocation item) {
        LightAllocation lightAllocation = converter.apply(item);
        reactor.pushEvent(new AllocationAddedEvent(lightAllocation));
    }

    @Override
    public void onUpdate(Allocation oldItem, Allocation newItem) {
        LightAllocation oldLightAllocation = converter.apply(oldItem);
        LightAllocation newLightAllocation = converter.apply(newItem);
        reactor.pushEvent(new AllocationUpdatedEvent(oldLightAllocation, newLightAllocation));
    }

    @Override
    public void onRemove(Allocation removedItem) {
        LightAllocation lightAllocation = converter.apply(removedItem);
        reactor.pushEvent(new AllocationRemovedEvent(lightAllocation));
    }
}
