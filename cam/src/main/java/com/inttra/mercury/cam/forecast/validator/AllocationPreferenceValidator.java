package com.inttra.mercury.cam.forecast.validator;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;

import java.util.List;

public class AllocationPreferenceValidator {

    public boolean isCorrectOrder(List<AllocationPreference> preferences) {
        boolean correctOrder = true;

        boolean nacFound = false;

        for (int i = preferences.size() - 1; i >= 0; i--) {
            if (preferences.get(i).getRateType() == RateType.FAK) {
                if (nacFound) {
                    correctOrder = false;
                    break;
                }
            } else if (preferences.get(i).getRateType() == RateType.NAC) {
                nacFound = true;
            }
        }

        return correctOrder;
    }

    public boolean hasCarrierAndContract(AllocationPreference allocationPreference) {
        return allocationPreference.getContractId() != null
                && allocationPreference.getCarrierParticipantId() != null;
    }
}
