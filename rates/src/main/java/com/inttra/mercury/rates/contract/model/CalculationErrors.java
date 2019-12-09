package com.inttra.mercury.rates.contract.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CalculationErrors {
    @JsonProperty("CalculationError")
    @JacksonXmlElementWrapper(useWrapping = false)
    List<CalculationError> calculationError;
}
