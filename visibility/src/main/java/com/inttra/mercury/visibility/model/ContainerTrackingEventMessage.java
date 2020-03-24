package com.inttra.mercury.visibility.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContainerTrackingEventMessage {
    private long txSetHdrNumber;
    private String carrierScac;
    private String statusCode;
    private Date statusDate;
    private String statusLocationCode;
    private String equipmentId;
    private String equipmentTypeId;
    private String sealNumber;
    private String carrierReferenceNumber;
    private String vesselName;
    private String conveyanceNumber;
    private String fullEmptyIndicatorCode;
    private String zip;
    private Geography statusLocation;
    private ContainerType equipmentType;
    private String fullEmptyIndicatorDescription;
    private String statusDescription;
}
