package com.inttra.mercury.vas.model.inttra;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Represents a party identifying information")
public class PartyIdentificator {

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
