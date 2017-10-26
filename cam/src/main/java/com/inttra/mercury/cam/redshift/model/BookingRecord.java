package com.inttra.mercury.cam.redshift.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BookingRecord {

    private Long sourceVersionId;
    private Integer statusId;
    private String statusDescription;
    private Integer bookerCompanyId;
    private Integer carrierCompanyId;
    private String mainPortOfLoadUnlocode;
    private LocalDateTime mainEstimatedDepartureDateTime;
    private String mainTransportName;
    private String mainConveyanceNumber;
    private String mainPortOfDischargeUnlocode;

    private List<ReferenceRecord> references;
    private List<PartyRecord> parties;
    private List<ContainerRecord> containers;
}
