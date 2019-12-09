package com.inttra.mercury.rates.contract.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlCData;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CalculationError {
    @JacksonXmlCData
    @JsonProperty("Error")
    private String error;
}
