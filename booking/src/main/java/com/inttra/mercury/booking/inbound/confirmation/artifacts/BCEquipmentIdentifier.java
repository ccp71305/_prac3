package com.inttra.mercury.booking.inbound.confirmation.artifacts;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BCEquipmentIdentifier {
    private Boolean isActual;

    private String value;
}
