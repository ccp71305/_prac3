package com.inttra.mercury.cfast.dashboards.core.contract;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.StreamEventHandler;
import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import com.inttra.mercury.cfast.dashboards.framework.ConditionalFlatView;
import com.inttra.mercury.cfast.dashboards.framework.Pipe;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.framework.VersionRemovePredicate;
import com.inttra.mercury.cfast.dashboards.framework.VersionUpdatePredicate;

import java.util.function.Function;
import java.util.function.Predicate;

@Singleton
public class ContractEventHandler extends ConditionalFlatView<String, LightContract> implements StreamEventHandler {
    private final Pipe<LightContract, LightContract> pipe;

    @Inject
    public ContractEventHandler(Store<String, LightContract> store) {
        super(store, new ContractsWithDatesPredicate(), new VersionUpdatePredicate<>(), new VersionRemovePredicate<>());
        pipe = new Pipe<>(Function.identity(), this);
    }

    public void handleEvent(BaseStreamEvent event) {
        StreamEventType type = event.getType();
        switch (type) {
            case CONTRACT_ADDED:
                pipe.onAdd(((ContractAddedEvent) event).getItem());
                break;
            case CONTRACT_UPDATED:
                ContractUpdatedEvent realEvent = (ContractUpdatedEvent) event;
                pipe.onUpdate(realEvent.getOldItem(), realEvent.getNewItem());
                break;
            case CONTRACT_REMOVED:
                pipe.onRemove(((ContractRemovedEvent) event).getItem());
                break;
            default: break;
        }
    }

    private static class ContractsWithDatesPredicate implements Predicate<LightContract> {

        @Override
        public boolean test(LightContract contract) {
            return contract.getEffectiveFrom() != null
                    && contract.getEffectiveUntil() != null;
        }
    }
}
