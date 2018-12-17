package com.inttra.mercury.cfast.dashboards.carrier.predicate.summary;

import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang.StringUtils;

import java.util.Objects;
import java.util.function.Predicate;

@EqualsAndHashCode
public class SupplyAggregatePredicate implements Predicate<SupplyAggregate> {
    private final Integer serviceId;
    private final Integer carrierId;
    private final String tradeLane;
    private final int globalParticipantId;

    public SupplyAggregatePredicate(Integer serviceId, Integer carrierId, String tradeLane, int globalParticipantId) {
        this.serviceId = serviceId;
        this.carrierId = carrierId;
        this.tradeLane = tradeLane;
        this.globalParticipantId = globalParticipantId;
    }

    @Override
    public boolean test(SupplyAggregate supplyAggregate) {
        final SupplyAggrKey key = supplyAggregate.getKey();
        return key.getGlobalParticipantId() == globalParticipantId
                && (serviceId == null || serviceId == key.getServiceId())
                && (carrierId == null || carrierId == key.getCarrierId())
                && (StringUtils.isBlank(tradeLane) || Objects.equals(key.getTradeLane(), tradeLane));
    }
}
