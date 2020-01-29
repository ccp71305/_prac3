package com.inttra.mercury.rates.contract.model.tm;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BatchFreightCalculationList {

    @JsonProperty("RequestFreightCalculationFailed" )
    @JsonIgnore
    private RequestFreightCalculationFailed requestFreightCalculationFailed;

    @JsonIgnore
    public RequestFreightCalculationFailed getRequestFreightCalculationFailed() {
        return requestFreightCalculationFailed;
    }

    @JsonProperty("FreightCalculationList")
    private FreightCalculationList freightCalculationList;
}
