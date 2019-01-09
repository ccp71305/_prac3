package com.inttra.mercury.cam.forecast.model;

import com.google.common.base.Preconditions;
import com.google.inject.Singleton;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;

@Singleton
public final class ForecastHeaderMapper {
    public ForecastHeader toHeader(Forecast forecast) {
        Preconditions.checkNotNull(forecast, "forecast");

        ForecastDetails details = Optional.ofNullable(forecast.getDetails())
                .orElse(new ForecastDetails());
        List<AllocationPreference> allocationPreferences = Optional.ofNullable(details.getAllocationPreferences())
                .orElse(emptyList());

        return ForecastHeader.builder()
                .containerType(details.getContainerType())
                .customerKey(details.getCustomerKey())
                .portOfLoadId(details.getPortOfLoad() != null ? details.getPortOfLoad().getLocationId() : null)
                .portOfDischargeId(details.getPortOfDischarge() != null ? details.getPortOfDischarge().getLocationId() : null)
                .allocationPreferenceHeaders(allocationPreferences.stream()
                        .filter(Objects::nonNull).map(this::toHeader).collect(toList()))
                .build();
    }

    private AllocationPreferenceHeader toHeader(AllocationPreference allocationPreference) {
        return AllocationPreferenceHeader.builder()
                .carrierParticipantId(allocationPreference.getCarrierParticipantId())
                .contractId(allocationPreference.getContractId())
                .rateType(allocationPreference.getRateType())
                .serviceId(allocationPreference.getServiceId())
                .build();
    }
}
