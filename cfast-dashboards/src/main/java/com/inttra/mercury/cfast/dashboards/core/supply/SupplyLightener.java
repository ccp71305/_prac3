package com.inttra.mercury.cfast.dashboards.core.supply;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.ddbmodel.Supply;
import com.inttra.mercury.cfast.ddbmodel.SupplyBooking;

import java.util.List;
import java.util.function.Function;

import static java.util.Collections.emptyList;
import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;

@Singleton
public class SupplyLightener implements Function<Supply, LightSupply> {
    @Override
    public LightSupply apply(Supply supply) {
        int supplyBooking = 0;
        if (supply.getBookings() != null) {
            supplyBooking = supply.getBookings().stream()
                    .mapToInt(SupplyBooking::getBookedTeu).sum();
        }
        return LightSupply.builder()
                .uniqueId(supply.getUniqueId())
                .tradeLane(supply.getDetails().getTradeLane())
                .contractId(supply.getDetails().getContractId())
                .globalParticipantId(supply.getGlobalParticipantId())
                .carrierParticipantId(supply.getDetails().getCarrierParticipantId())
                .version(supply.getVersion())
                .qty(supply.getTeuQuantity())
                .supplyBookedQty(supplyBooking)
                .build();
    }
}
