package com.inttra.mercury.visibility.common.model.versions.v1.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "VesselDetail_v1")
public class VesselDetail_v1 {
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
}
