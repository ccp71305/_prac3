package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class BookingSummary {

    @Column(index = 0)
    private String status;

    @Column(index = 1)
    private String carrierName;

    @Column(index = 2)
    private String carrierBookingNumber;

    @Column(index = 3)
    private String plorLocation;

    @Column(index = 4)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plorETD;

    @Column(index = 5)
    private String polLocation;

    @Column(index = 6)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date polETD;

    @Column(index = 7)
    private String podLocation;

    @Column(index = 8)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date podETA;

    @Column(index = 9)
    private String plodLocation;

    @Column(index = 10)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plodETA;

    @Column(index = 11)
    private int totalContainerCount;

    @Column(index = 12)
    private String cargoDescription;

    @Column(index = 13)
    private String reeferShipment;

    @Column(index = 14)
    private String hazmatShipment;

    @Column(index = 15)
    private String shipperReferenceNumbers;

    @Column(index = 16)
    private String customerShipmentId;

    @Column(index = 17)
    private String forwarderReferenceNumbers;

    @Column(index = 18)
    private String contractNumbers;

    @Column(index = 19)
    private String inttraReferenceNumbers;

    @Column(index = 20)
    private String childBookingNumbers;

    @Column(index = 21)
    private String bookingType;

    @Column(index = 22)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastUpdatedDate;
}
