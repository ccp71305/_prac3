package com.inttra.mercury.cam.forecast.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.repository.HeaderKeyFactory;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;

@Singleton
public class ForecastHeaderKeyFactory implements HeaderKeyFactory<Forecast> {
    private static final String SEPARATOR = "|";

    public String createHeaderHashKey(Forecast forecast) {
        ForecastDetails details = Optional.ofNullable(forecast.getDetails()).orElse(new ForecastDetails());

        List<?> key = asList(
                forecast.getGlobalParticipantId(),
                details.getCustomerKey(),
                details.getPortOfLoad() != null ? details.getPortOfLoad().getLocationId() : null,
                details.getPortOfDischarge() != null ? details.getPortOfDischarge().getLocationId() : null,
                details.getContainerType());

        List<?> keyOfAllocationPreferences = keyFromAllocationPreferences(
                details.getAllocationPreferences());

        List<?> fullKey = Stream.of(key, keyOfAllocationPreferences)
                .flatMap(List::stream)
                .collect(toList());

        return hashKey(fullKey);
    }

    private List<?> keyFromAllocationPreferences(List<AllocationPreference> allocationPreferences) {
        if (allocationPreferences == null) {
            return emptyList();
        }
        return allocationPreferences.stream()
                .filter(Objects::nonNull)
                .map(this::keyFromAllocationPreference)
                .flatMap(List::stream)
                .collect(toList());
    }

    private List<?> keyFromAllocationPreference(AllocationPreference allocationPreference) {
        return asList(
                allocationPreference.getRateType(),
                allocationPreference.getCarrierParticipantId(),
                allocationPreference.getContractId(),
                allocationPreference.getServiceId()
        );
    }

    private String hashKey(List<?> items) {
        return items.stream()
                .map(this::stringOrEmptyString)
                .collect(joining(SEPARATOR));
    }

    private String stringOrEmptyString(Object object) {
        return object != null ? object.toString() : StringUtils.EMPTY;
    }
}
