package com.inttra.mercury.cam.supply.search;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.function.Predicate;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManualSearchCriteria {
    private Integer portOfLoadLocationId;
    private Integer portOfDischargeLocationId;
    private RateType rateType;
    private Integer carrierId;
    private String contractId;
    private Integer carrierServiceId;
    private String tradeLane;

    Predicate<Supply> getRateTypePredicate() {
        return (supply) -> rateType == null || supply.getRateType() == rateType;
    }

    Predicate<Supply> getCarrierIdPredicate() {
        return (supply) -> carrierId == null || carrierId.equals(supply.getDetails().getCarrierParticipantId());
    }

    Predicate<Supply> getContractIdPredicate() {
        return (supply) -> StringUtils.isBlank(contractId) || contractId.equals(supply.getDetails().getContractId());
    }

    Predicate<Supply> getTradeLanePredicate() {
        return (supply) -> StringUtils.isBlank(tradeLane) || tradeLane.equals(supply.getDetails().getTradeLane());
    }

    Predicate<Supply> getCarrierServiceIdPredicate() {
        return (supply) -> carrierServiceId == null || carrierServiceId.equals(supply.getDetails().getServiceId());
    }
}

