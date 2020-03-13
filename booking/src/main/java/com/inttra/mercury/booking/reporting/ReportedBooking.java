package com.inttra.mercury.booking.reporting;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportedBooking {

    private Set<String> companyIds;

    private OffsetDateTime createdDateUtc;

    private OffsetDateTime lastModifiedDateUtc;

    private String state;

    private String inttraReferenceNumber;

    private String carrierReferenceNumber;

    private String contractNumber;

    private Set<String> shipperReferenceNumbers;

    private Set<String> forwarderReferenceNumbers;

    private Set<String> purchaseOrderNumbers;

    private Set<String> billOfLadingNumbers;

    private String tariffNumber;

    private Set<String> contractPartyReferenceNumbers;

    private Set<String> consigneeReferenceNumbers;

    private ReportedLocation placeOfReceipt;

    private ReportedLocation placeOfDelivery;

    private ReportedLocation prohibitedTransshipmentLocation;

    private ReportedLocation requestedTransshipmentLocation;

    private ReportedLocation bookingOffice;

    private ReportedLocation placeOfPayment;

    private ReportedLocation placeOfLoad;

    private ReportedLocation placeOfDischarge;

    private ReportedLocation blReleaseOffice;

    private ReportedLocation goodsOrigin;

    private ReportedLocation lastNonUSPort;

    private ReportedLocation firstUSPort;

    private ReportedLocation firstForeignPortOfAcceptance;

    private ReportedLocation finalPortForAMSDocumentation;






}
