package com.inttra.mercury.cfast.dashboards.core.contract;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;
import com.inttra.mercury.cfast.ddbmodel.Contract;

@Singleton
public class ContractsToReactorStreamer implements Subscriber<Contract> {
    private final Reactor reactor;
    private final ContractLightener converter;

    @Inject
    public ContractsToReactorStreamer(Reactor reactor, ContractLightener converter) {
        this.reactor = reactor;
        this.converter = converter;
    }

    @Override
    public void onAdd(Contract item) {
        LightContract lightContract = converter.apply(item);
        reactor.pushEvent(new ContractAddedEvent(lightContract));
    }

    @Override
    public void onUpdate(Contract oldItem, Contract newItem) {
        LightContract oldLightContract = converter.apply(oldItem);
        LightContract newLightContract = converter.apply(newItem);
        reactor.pushEvent(new ContractUpdatedEvent(oldLightContract, newLightContract));
    }

    @Override
    public void onRemove(Contract removedItem) {
        LightContract lightContract = converter.apply(removedItem);
        reactor.pushEvent(new ContractRemovedEvent(lightContract));
    }
}
