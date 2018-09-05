package com.inttra.mercury.cfast.dashboards.core.supply;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.ddbmodel.Supply;
import com.inttra.mercury.cfast.ddbmodel.SupplyBooking;
import com.inttra.mercury.cfast.ddbmodel.SupplyBy;

import java.util.function.Function;

@Singleton
public class SupplyLightener implements Function<Supply, LightSupply> {
    @Override
    public LightSupply apply(Supply supply) {
        int supplyBooking = 0;
        if (supply.getBookings() != null) {
            supplyBooking = supply.getBookings().stream()
                    .mapToInt(SupplyBooking::getBookedTeu).sum();
        }

        int portOfLoadId = LightSupply.NO_PORT;
        if (supply.getDetails().getSupplyBy() == SupplyBy.PORT
                && supply.getPort() != null) {
            portOfLoadId = supply.getPort().getLocationId();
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
                .serviceId(supply.getDetails().getServiceId())
                .yearAndWeek(supply.getYearAndWeek())
                .rateType(supply.getRateType())
                .portOfLoad(portOfLoadId)
                .build();
    }
}
