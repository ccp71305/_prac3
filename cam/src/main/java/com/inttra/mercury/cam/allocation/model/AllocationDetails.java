package com.inttra.mercury.cam.allocation.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.Seaport;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@EqualsAndHashCode(of = {"supplyId", "forecastId"})

public class AllocationDetails {

    private String allocationId;

    private String supplyId;

    private String forecastId;

    private int yearAndWeek;

    private int quantity;

    private int teuQuantity;

    private String containerType;

    private String containerTypeDescription;

    private String customerName;

    private String customerAlias;

    private String portOfLoad;

    private String portOfDischarge;

    private String carrierSCACCode;

    private String carrierName;

    private String contractNumber;

    private String tradeLane;

    private String carrierServiceCode;

    private String carrierServiceName;

}
