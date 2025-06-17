package com.inttra.mercury.oceanschedules.process.common.model.external.cma;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class CutOff {
    private PortCutoff portCutoff;
    private Vgm vgm;
    private StandardBookingAcceptance standardBookingAcceptance;
    private ShippingInstructionAcceptance shippingInstructionAcceptance;
}
