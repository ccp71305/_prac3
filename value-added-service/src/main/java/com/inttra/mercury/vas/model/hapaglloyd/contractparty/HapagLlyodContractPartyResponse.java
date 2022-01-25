package com.inttra.mercury.vas.model.hapaglloyd.contractparty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HapagLlyodContractPartyResponse {

    private HapagLloydContractPartyIdentificator contractPartyIdentifier;

    private String contractPartyShortName;

    private String validityOfContract;
}
