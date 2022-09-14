package com.inttra.mercury.dgs.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DGSDetails {
    private String id;
    private String imdgVersion;
    private String undgNumber;
    private String imoClass1;
    private String imoClass2;
    private String imoClass3;
    private String properShippingName;
    private String variant;
    private String technicalName;
    private String marinePollutant;
    private String emsNumber;
    private String limitedQuantity;
    private String exceptedQuantity;
    private String packingGroups;
    private String segregationGroup;
    private String flashPoint;
    private String flashpointTemperatureUOM;
    
    private String controlTemperature;
    private String emergencyTemperature;
}
