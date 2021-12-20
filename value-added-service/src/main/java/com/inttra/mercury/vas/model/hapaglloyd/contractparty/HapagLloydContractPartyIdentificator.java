package com.inttra.mercury.vas.model.hapaglloyd.contractparty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HapagLloydContractPartyIdentificator {

    private String name;
    private String supplement;

    public String getContractPartyIdentificatorString() {
        String partyIdentificator = null;
        if (null != name && null != supplement) {
            partyIdentificator = name + "-" + supplement;
        }

        return partyIdentificator;
    }
}
