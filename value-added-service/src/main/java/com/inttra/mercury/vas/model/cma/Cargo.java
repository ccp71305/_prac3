package com.inttra.mercury.vas.model.cma;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.vas.model.cma.constants.VolumeUom;
import com.inttra.mercury.vas.model.cma.constants.WeightUom;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cargo {
    private String equipmentSizeType;
    //added for v2 vas CMA ION-2755 - start
    private String equipmentIsoCode;
    private String equipmentGroupIsoCode;
    //added for v2 vas CMA ION-2755 - end
    private Integer numberOfPackages;
    private String commodityCode;
    private Double totalNetWeight;
    private WeightUom weightUom;
    private Double volume;
    private VolumeUom volumeUom;
    private Boolean hazardous;
    private Boolean oversize;
    private Boolean reefer;
    private Boolean shipperOwnedContainer;
}
