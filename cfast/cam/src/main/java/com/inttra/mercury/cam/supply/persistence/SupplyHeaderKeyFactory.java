package com.inttra.mercury.cam.supply.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.repository.HeaderKeyFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.SupplyHeader;
import org.apache.commons.lang.StringUtils;

import java.util.List;

import static java.util.Arrays.asList;
import static java.util.stream.Collectors.joining;

@Singleton
public class SupplyHeaderKeyFactory implements HeaderKeyFactory<SupplyHeader> {
    private static final String SEPARATOR = "|";

    public String createHeaderHashKey(TenantContext tenantContext, SupplyHeader header) {
        List<?> key = asList(
                tenantContext.getGlobalParticipantId(),
                header.getCarrierParticipantId(),
                header.getContractId(),
                header.getTradeLane(),
                header.getServiceId(),
                header.getSupplyBy(),
                header.getRateType(),
                header.getPortId()
        );

        return hashKey(key);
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
