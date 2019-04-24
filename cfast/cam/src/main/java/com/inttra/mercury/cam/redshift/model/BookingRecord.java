package com.inttra.mercury.cam.redshift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingRecord {

    private Long bookingId;
    private Integer statusId;
    private String statusDescription;
    private LocalDateTime dateOfIssue;
    private Integer bookerCompanyId;
    private Integer carrierCompanyId;
    private String inttraReference;
    private String mainPortOfLoadUnlocode;
    private LocalDateTime mainEstimatedDepartureDateTime;
    private String mainTransportName;
    private String mainConveyanceNumber;
    private String mainPortOfDischargeUnlocode;
    private List<ReferenceRecord> references;
    private List<PartyRecord> parties;
    private List<ContainerRecord> containers;
}
