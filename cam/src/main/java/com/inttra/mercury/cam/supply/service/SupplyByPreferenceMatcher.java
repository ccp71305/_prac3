package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.supply.model.Supply;

public class SupplyByPreferenceMatcher {

    public boolean isMatching(AllocationPreference allocationPreference, Supply supply) {
        final RateType rateType = allocationPreference.getRateType();
        final Integer carrierParticipantId = allocationPreference.getCarrierParticipantId();
        final String contractId = allocationPreference.getContractId();
        final Integer serviceId = allocationPreference.getServiceId();

        boolean match = rateType == supply.getRateType();
        match &= carrierParticipantId == null || carrierParticipantId.equals(supply.getDetails().getCarrierParticipantId());
        match &= contractId == null || contractId.equals(supply.getDetails().getContractId());
        match &= serviceId == null || serviceId.equals(supply.getDetails().getServiceId());

        return match;
    }
}
