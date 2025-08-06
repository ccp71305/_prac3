package com.inttra.mercury.oceanschedules.process.common.model.external.cma;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ShippingInstructionAcceptance {
    private String local;
    private String utc;
}
