package com.inttra.mercury.cam.forecast.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.repository.HeaderKeyFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.AllocationPreferenceHeader;
import com.inttra.mercury.cam.forecast.model.ForecastHeader;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static java.util.Arrays.asList;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;

@Singleton
public class ForecastHeaderKeyFactory implements HeaderKeyFactory<ForecastHeader> {
    private static final String SEPARATOR = "|";

    public String createHeaderHashKey(TenantContext tenantContext, ForecastHeader header) {
        List<?> key = asList(
                tenantContext.getGlobalParticipantId(),
                header.getCustomerKey(),
                header.getPortOfLoadId(),
                header.getPortOfDischargeId(),
                header.getContainerType());

        List<?> keyOfAllocationPreferences = keyFromAllocationPreferenceHeaders(
                header.getAllocationPreferenceHeaders());

        List<?> fullKey = Stream.of(key, keyOfAllocationPreferences)
                .flatMap(List::stream)
                .collect(toList());

        return hashKey(fullKey);
    }

    private List<?> keyFromAllocationPreferenceHeaders(List<AllocationPreferenceHeader> allocationPreferenceHeaders) {
        return allocationPreferenceHeaders.stream()
                .filter(Objects::nonNull)
                .map(this::keyFromAllocationPreferenceHeader)
                .flatMap(List::stream)
                .collect(toList());
    }

    private List<?> keyFromAllocationPreferenceHeader(AllocationPreferenceHeader allocationPreferenceHeader) {
        return asList(
                allocationPreferenceHeader.getRateType(),
                allocationPreferenceHeader.getCarrierParticipantId(),
                allocationPreferenceHeader.getContractId(),
                allocationPreferenceHeader.getServiceId()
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
