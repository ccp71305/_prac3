package com.inttra.mercury.reportbridge.booking.persistence.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BookingVersion {

    @Valid
    @NotNull
    private Long versionId;

    @Valid
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date partitionDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date versionDate;

    @Valid
    @NotNull
    private String bookingId;
    private String sequenceNumber;
    private String status;
    private String channel;
    private String bookerId;
    private String bookerCountryName;
    private String carrierId;
    private String carrierCountryName;
    private String inttraReferenceNumber;
    private String carrierReferenceNumber;
    private String shipmentId;
    private String serviceType;
    private String moveType;
    private String mainConveyanceNumber;
    private String mainTransportName;
    private int totalContainerCount;
    private boolean hazmatFlag;
    private boolean reeferFlag;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateTime;
    private boolean nonInttraBooking;

    private String bookerName;
    private String carrierName;

    private Date portOfLoadETD;
    private Date portOfDischargeETA;

    private Date first_ConfirmedDate;
}
