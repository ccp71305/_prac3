package com.inttra.mercury.cam.supply.search;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Builder;
import lombok.Value;
import org.apache.commons.lang3.StringUtils;

import java.util.function.Predicate;

@Builder
@Value
public class ManualSearchCriteria {
    private Integer portOfLoadLocationId;
    private RateType rateType;
    private Integer carrierId;
    private String contractId;
    private Integer carrierServiceId;

    SeaportPredicate getSeaportPredicate(){
        return new SeaportPredicate(portOfLoadLocationId);
    }

    Predicate<Supply> getRateTypePredicate() {
        return (supply) -> rateType == null || supply.getRateType() == rateType;
    }

    Predicate<Supply> getCarrierIdPredicate() {
        return (supply) -> carrierId == null || carrierId.equals(supply.getDetails().getCarrierParticipantId());
    }

    Predicate<Supply> getContractIdPredicate() {
        return (supply) -> StringUtils.isBlank(contractId) || contractId.equals(supply.getDetails().getContractId());
    }

    Predicate<Supply> getCarrierServiceIdPredicate() {
        return (supply) -> carrierServiceId == null || carrierServiceId.equals(supply.getDetails().getServiceId());
    }
}

