package com.inttra.mercury.cfast.dashboards.carrier.predicate.details;

import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import lombok.EqualsAndHashCode;

import java.util.function.Predicate;

@EqualsAndHashCode
public class SupplyAggregatePredicate implements Predicate<SupplyAggregate> {
    private final int globalParticipantId;
    private final String tradeLane;
    private final int carrierId;
    private final Integer serviceId;

    public SupplyAggregatePredicate(int globalParticipantId, String tradeLane, int carrierId, Integer serviceId) {
        this.globalParticipantId = globalParticipantId;
        this.tradeLane = tradeLane;
        this.carrierId = carrierId;
        this.serviceId = serviceId;
    }

    @Override
    public boolean test(SupplyAggregate supplyAggregate) {
        SupplyAggrKey key = supplyAggregate.getKey();
        return key.getGlobalParticipantId() == globalParticipantId
                && (tradeLane == null || key.getTradeLane().equals(tradeLane))
                && (serviceId == null || serviceId == key.getServiceId())
                && key.getCarrierId() == carrierId;
    }
}
