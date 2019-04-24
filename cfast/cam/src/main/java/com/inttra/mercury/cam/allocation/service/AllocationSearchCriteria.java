package com.inttra.mercury.cam.allocation.service;

import com.inttra.mercury.cam.core.model.YearAndWeek;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.List;


@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public final class AllocationSearchCriteria {
    private Integer carrierParticipantId;
    private String contractNumber;
    private YearAndWeek sailDate;
    private List<String> portOfLoadLocationCodes;
    private List<String> portOfDischargeLocationCodes;
    private Integer globalParticipantId;
    private String consignor; //cargo sender
    private String consignee; //cargo receiver
}
