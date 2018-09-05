package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SupplyMatchPredicate {
    private int carrierParticipantId;
    private int portOfLoadId;
    private List<Integer> portOfLoadEquivalence;
    private int portOfDischargeId;
    private String contractNumber;
    private List<CarrierService> carrierServices;
    private YearAndWeek yearAndWeek;
}
