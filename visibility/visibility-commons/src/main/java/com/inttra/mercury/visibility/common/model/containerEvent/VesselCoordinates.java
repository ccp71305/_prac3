package com.inttra.mercury.visibility.common.model.containerEvent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class VesselCoordinates {
    @NotBlank
    @Size(max = 35)
    @ApiModelProperty(value = "Longitude position of container")
    private String longitude;

    @NotBlank
    @Size(max = 35)
    @ApiModelProperty(value = "Latitude position of container")
    private String latitude;
}
