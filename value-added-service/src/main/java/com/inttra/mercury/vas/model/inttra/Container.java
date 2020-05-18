package com.inttra.mercury.vas.model.inttra;


import lombok.Data;

@Data
public class Container {
    private String isoCode;
    private Integer quantity;
    private String hsCode;
    private Double totalNetWeight;
    private String totalNetWeightUom;
    private Double totalVolume;
    private String totalVolumeUom;
    private boolean hazardous;
    private boolean overSized;
    private boolean refrigerated;
    private boolean shipperOwned;
}
