package com.inttra.mercury.booking.inbound.confirmation.artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BCCharge {

    private ChargeType chargeType;
    private String chargeNote;
}
