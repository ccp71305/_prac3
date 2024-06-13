package com.inttra.mercury.oceanschedules.client.external.cma.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.ArrayList;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class CutOff {
    private PortCutoff portCutoff;
    private Vgm vgm;
    private StandardBookingAcceptance standardBookingAcceptance;
    private ShippingInstructionAcceptance shippingInstructionAcceptance;
}
