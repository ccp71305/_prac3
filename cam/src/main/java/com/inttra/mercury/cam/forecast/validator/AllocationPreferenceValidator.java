package com.inttra.mercury.cam.forecast.validator;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;

import java.util.List;
import java.util.function.Predicate;

public class AllocationPreferenceValidator {

    public boolean isFAKWithoutCarrierTheLastOne(List<AllocationPreference> preferences) {
        final Predicate<AllocationPreference> fakAllocationWithNoCarrier = ap -> RateType.FAK.equals(ap.getRateType()) && (ap.getCarrierParticipantId() == null);
        final Predicate<Integer> notLastElement = index -> index < preferences.size();

        int index = 0;
        for (AllocationPreference ap : preferences) {
            index++;
            if (fakAllocationWithNoCarrier.test(ap) && notLastElement.test(index)) {
                return false;
            }
        }

        return true;
    }


    public boolean hasCarrierAndContract(AllocationPreference allocationPreference) {
        return allocationPreference.getContractId() != null
                && allocationPreference.getCarrierParticipantId() != null;
    }
}
