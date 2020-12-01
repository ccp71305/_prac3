package com.inttra.mercury.visibility.model.containerEvent;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class VesselDetail {
    private String vesselName;
    private String imoNumber;
    private String mmsiNumber;
    private String vesselOperator;
    private String vesselCountryFlag;

}
