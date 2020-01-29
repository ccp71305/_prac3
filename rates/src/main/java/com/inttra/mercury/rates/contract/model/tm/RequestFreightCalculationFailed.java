package com.inttra.mercury.rates.contract.model.tm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({
        "ValidationErrors", "SearchError", "RequestFreightCalculation"
})
public class RequestFreightCalculationFailed {
    @JsonProperty("ValidationErrors")
    private ValidationErrors validationErrors;

    @JsonProperty("SearchError")
    private String searchError;

    @JsonProperty("RequestFreightCalculation")
    private RequestFreightCalculation requestFreightCalculation;
}
