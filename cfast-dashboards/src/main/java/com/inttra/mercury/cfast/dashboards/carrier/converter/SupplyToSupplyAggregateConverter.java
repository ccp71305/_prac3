package com.inttra.mercury.cfast.dashboards.carrier.converter;

import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;

import java.util.function.Function;

public class SupplyToSupplyAggregateConverter implements Function<LightSupply, SupplyAggregate> {
    @Override
    public SupplyAggregate apply(LightSupply supply) {
        return SupplyAggregate.builder()
                .key(SupplyAggrKey.builder()
                        .globalParticipantId(supply.getGlobalParticipantId())
                        .contractId(supply.getContractId())
                        .tradeLane(supply.getTradeLane())
                        .carrierId(supply.getCarrierParticipantId())
                        .serviceId(supply.getServiceId())
                        .build())
                .totalQty(supply.getQty())
                .totalAllocated(supply.getAllocatedQty())
                .totalBooked(supply.getAllocationBookedQty() + supply.getSupplyBookedQty())
                .build();
    }
}
