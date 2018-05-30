package com.inttra.mercury.cam.allocation.service;

import com.inttra.mercury.cam.core.model.YearAndWeek;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.List;

@RequiredArgsConstructor
@Getter
@ToString
@Builder
public final class AllocationSearchCriteria {
    private final Integer carrierParticipantId;
    private final String contractNumber;
    private final YearAndWeek sailDate;
    private final List<String> portOfLoadLocationCodes;
    private final List<String> portOfDischargeLocationCodes;
    private final Integer globalParticipantId;
    private final String consignor; //cargo sender
    private final String consignee; //cargo receiver
}
