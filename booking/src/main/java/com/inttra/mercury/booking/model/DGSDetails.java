package com.inttra.mercury.booking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DGSDetails {
    private String imdgVersion;
    private String undgNumber;
    private String imoClass1;
    private String imoClass2;
    private String imoClass3;
    private String properShippingName;
    private String packagingGroups;
    private String variant;
    private String variantDescription;
    private String technicalName;
    private String marinePollutant;
    private String ems;
    private String aggregationState;
    private String limitedQuantity;
    private String exceptedQuantity;
    private String packingGroups;
    private String seggregationGroup;
    private String flashPoint;
    private String flashPointUOM;
    private String controlTemperature;
    private String emergencyTemperature;
}
