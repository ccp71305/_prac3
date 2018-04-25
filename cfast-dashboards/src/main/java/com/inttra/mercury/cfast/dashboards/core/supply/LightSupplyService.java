package com.inttra.mercury.cfast.dashboards.core.supply;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.framework.Store;

import java.util.List;
import java.util.Optional;

@Singleton
public class LightSupplyService {
    private final Store<String, LightSupply> semiAggrSupplyStore;

    @Inject
    public LightSupplyService(@Bindings.SemiAggrSupplyStore Store<String, LightSupply> semiAggrSupplyStore) {
        this.semiAggrSupplyStore = semiAggrSupplyStore;
    }

    public List<LightSupply> getSuppliesBy(int globalParticipantId, int carrierId, String contractId, String tradeLane) {
        return semiAggrSupplyStore.query(lightSupply ->
                lightSupply.getGlobalParticipantId() == globalParticipantId
                        && lightSupply.getCarrierParticipantId() == carrierId
                        && lightSupply.getContractId().equals(contractId)
                        && (tradeLane == null || lightSupply.getTradeLane().equals(tradeLane)));
    }

    public Optional<LightSupply> getSupplyBy(int globalParticipantId, int carrierId, String contractId, String tradeLane) {
        return getSuppliesBy(globalParticipantId, carrierId, contractId, tradeLane)
                .stream()
                .findFirst();
    }
}
