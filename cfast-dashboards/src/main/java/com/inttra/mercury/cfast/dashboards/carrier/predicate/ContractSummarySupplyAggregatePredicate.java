package com.inttra.mercury.cfast.dashboards.carrier.predicate;

import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import lombok.EqualsAndHashCode;

import java.util.function.Predicate;

@EqualsAndHashCode
public class ContractSummarySupplyAggregatePredicate implements Predicate<SupplyAggregate> {
    private final int globalParticipantId;
    private final String tradeLane;
    private final int carrierId;

    public ContractSummarySupplyAggregatePredicate(int globalParticipantId, String tradeLane, int carrierId) {
        this.globalParticipantId = globalParticipantId;
        this.tradeLane = tradeLane;
        this.carrierId = carrierId;
    }

    @Override
    public boolean test(SupplyAggregate supplyAggregate) {
        SupplyAggrKey key = supplyAggregate.getKey();
        return key.getGlobalParticipantId() == globalParticipantId
                && (tradeLane == null || key.getTradeLane().equals(tradeLane))
                && key.getCarrierId() == carrierId;
    }
}
