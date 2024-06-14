package com.inttra.mercury.oceanschedules.client.external.cma.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ShippingInstructionAcceptance {
    private String local;
    private String utc;
}
