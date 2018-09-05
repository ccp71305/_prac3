package com.inttra.mercury.cam.allocation.model;

import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AllocationDetails {

    private String allocationId;

    private String supplyId;

    private String forecastId;

    private List<String> fFReferenceNumbers;

    private int yearAndWeek;

    private Integer containerQuantity;

    private int allocatedTeu;

    private int bookedTeu;

    private RateType rateType;

    private String containerType;

    private String containerTypeDescription;

    private String customerKey;

    private String customerName;

    private String customerAlias;

    private Seaport portOfLoad;

    private Seaport portOfDischarge;

    private Integer carrierId;

    private String carrierName;

    private String contractNumber;

    private String tradeLane;

    private Integer carrierServiceId;

    private String carrierServiceName;

    private Audit audit;
}
