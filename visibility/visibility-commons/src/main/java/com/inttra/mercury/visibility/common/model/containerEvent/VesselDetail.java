package com.inttra.mercury.visibility.common.model.containerEvent;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Size;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class VesselDetail {
    @Size(max = 35)
    private String vesselName;
    @Size(max = 9)
    private String imoNumber;
    @Size(max = 9)
    private String mmsiNumber;
    @Size(max = 17)
    private String vesselOperator;
    @Size(max = 3)
    private String vesselCountryFlag;
    @Valid
    private VesselCoordinates lastKnownCoordinates;
}
