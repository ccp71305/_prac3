package com.inttra.mercury.cam.allocation.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@RequiredArgsConstructor
@Getter
@ToString(includeFieldNames=true)
public class AllocationSearchCriteria {
    private final Integer carrierParticipantId;
    private final String contractNumber;
    private final Integer yearWeek; //sail date
    private final Integer portOfLoadLocationId;
    private final Integer portOfDischargeLocationId;
    private final Integer teuQuantity;
    private final Integer globalParticipantId;
    private final Integer inttraCompanyId;
    private final Integer consignor; //cargo sender
    private final Integer consignee; //cargo receiver
    private final String containerType;
}
