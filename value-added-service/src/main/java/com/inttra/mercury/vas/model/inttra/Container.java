package com.inttra.mercury.vas.model.inttra;


import com.inttra.mercury.vas.model.inttra.constants.VolumeUom;
import com.inttra.mercury.vas.model.inttra.constants.WeightUom;
import lombok.Data;

@Data
public class Container {
    private String isoCode;
    private Integer quantity;
    private String hsCode;
    private Double totalNetWeight;
    private WeightUom totalNetWeightUom;
    private Double totalVolume;
    private VolumeUom totalVolumeUom;
    private boolean hazardous;
    private boolean overSized;
    private boolean refrigerated;
    private boolean shipperOwned;
    private boolean nonActiveRefrigerated;
}
