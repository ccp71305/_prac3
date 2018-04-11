package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.framework.Store;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Optional;

@Singleton
public class LightSupplyService {
    private final Store<String, LightSupply> semiAggrSupplyStore;

    @Inject
    public LightSupplyService(@Bindings.SemiAggrSupplyStore Store<String, LightSupply> semiAggrSupplyStore) {
        this.semiAggrSupplyStore = semiAggrSupplyStore;
    }

    public List<LightSupply> getSuppliesBy(int globalParticipantId, int carrierId, @Nonnull String contractId, String tradeLane) {
        return semiAggrSupplyStore.query(lightSupply ->
                lightSupply.getGlobalParticipantId() == globalParticipantId
                        && lightSupply.getCarrierParticipantId() == carrierId
                        && lightSupply.getContractId().equals(contractId)
                        && (tradeLane == null || lightSupply.getTradeLane().equals(tradeLane)));
    }

    public Optional<LightSupply> getSupplyBy(int globalParticipantId, int carrierId, @Nonnull String contractId, String tradeLane) {
        return getSuppliesBy(globalParticipantId, carrierId, contractId, tradeLane)
                .stream()
                .findFirst();
    }
}
