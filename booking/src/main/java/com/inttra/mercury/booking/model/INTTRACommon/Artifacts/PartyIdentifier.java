package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyIdentifierType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartyIdentifier {
    private PartyIdentifierType type;
    private String value;
}
