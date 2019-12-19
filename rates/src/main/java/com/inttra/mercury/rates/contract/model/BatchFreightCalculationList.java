package com.inttra.mercury.rates.contract.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BatchFreightCalculationList {

    @ApiModelProperty(hidden = true)
    @JsonProperty("RequestFreightCalculationFailed")
    private RequestFreightCalculationFailed requestFreightCalculationFailed;

    @JsonProperty("FreightCalculationList")
    private FreightCalculationList freightCalculationList;
}
