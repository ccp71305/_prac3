package com.inttra.mercury.cam.supply.model;

import com.google.common.base.Preconditions;
import com.google.inject.Singleton;

import java.util.Optional;

@Singleton
public final class SupplyHeaderMapper {
    public SupplyHeader toHeader(Supply supply) {
        Preconditions.checkNotNull(supply, "supply");

        SupplyDetails details = Optional.ofNullable(supply.getDetails())
                .orElse(new SupplyDetails());

        return SupplyHeader.builder()
                .contractId(details.getContractId())
                .tradeLane(details.getTradeLane())
                .carrierParticipantId(details.getCarrierParticipantId())
                .portId(supply.getPort() != null ? supply.getPort().getLocationId() : null)
                .serviceId(details.getServiceId())
                .rateType(supply.getRateType())
                .supplyBy(details.getSupplyBy())
                .build();
    }
}
