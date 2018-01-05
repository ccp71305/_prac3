package com.inttra.mercury.cam.allocation.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.List;

@RequiredArgsConstructor
@Getter
@ToString
public class AllocationSearchCriteria {
    private final Integer carrierParticipantId;
    private final String contractNumber;
    private final Integer yearWeek; //sail date
    private final List<String> portOfLoadLocationCodes;
    private final List<String> portOfDischargeLocationCodes;
    private final Integer teuQuantity;
    private final Integer globalParticipantId;
    private final Integer inttraCompanyId;
    private final Integer consignor; //cargo sender
    private final Integer consignee; //cargo receiver
    private final String containerType;
}
