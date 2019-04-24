package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplyMatchPredicate {
    private int carrierParticipantId;
    private int portOfLoadId;
    private List<Integer> portOfLoadEquivalence;
    private int portOfDischargeId;
    private String contractNumber;
    private List<CarrierService> carrierServices;
    private YearAndWeek yearAndWeek;
}
