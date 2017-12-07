package com.inttra.mercury.cam.allocation.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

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

    private double bookedTeu;

    private RateType rateType;

    private String containerType;

    private String containerTypeDescription;

    private String customerName;

    private Seaport portOfLoad;

    private Seaport portOfDischarge;

    private String carrierName;

    private String contractNumber;

    private String tradeLane;

    private String carrierServiceName;

    private Audit audit;
}
