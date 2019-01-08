package com.inttra.mercury.cam.supply.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.repository.HeaderKeyFactory;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Optional;

import static java.util.Arrays.asList;
import static java.util.stream.Collectors.joining;

@Singleton
public class SupplyHeaderKeyFactory implements HeaderKeyFactory<Supply> {
    private static final String SEPARATOR = "|";

    public String createHeaderHashKey(Supply supply) {
        SupplyDetails details = Optional.ofNullable(supply.getDetails()).orElse(new SupplyDetails());

        List<?> key = asList(
                supply.getGlobalParticipantId(),
                details.getCarrierParticipantId(),
                details.getContractId(),
                details.getTradeLane(),
                details.getServiceId(),
                details.getSupplyBy(),
                supply.getRateType(),
                supply.getPort() != null ? supply.getPort().getLocationId() : null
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
