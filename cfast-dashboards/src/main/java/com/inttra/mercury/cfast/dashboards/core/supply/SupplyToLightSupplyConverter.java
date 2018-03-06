package com.inttra.mercury.cfast.dashboards.core.supply;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.ddbmodel.Supply;

import java.util.function.Function;

@Singleton
public class SupplyToLightSupplyConverter implements Function<Supply, LightSupply> {
    @Override
    public LightSupply apply(Supply supply) {
        return LightSupply.builder()
                .uniqueId(supply.getUniqueId())
                .tradeLane(supply.getDetails().getTradeLane())
                .contractId(supply.getDetails().getContractId())
                .globalParticipantId(supply.getGlobalParticipantId())
                .carrierParticipantId(supply.getDetails().getCarrierParticipantId())
                .version(supply.getVersion())
                .yearAndWeek(supply.getYearAndWeek())
                .qty(supply.getTeuQuantity())
                .build();
    }
}
