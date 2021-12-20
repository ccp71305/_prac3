package com.inttra.mercury.vas.model.hapaglloyd.contractparty;

import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HapagLlyodContractPartyResponse {

    private String id;

    private String carrierUniqueResponseId;

    private HapagLloydContractPartyIdentificator contractPartyIdentificator;

    private String contractPartyShortName;

    private String validityOfContract;

    private String contractOrTariffNumber;

    private ErrorResponse error;


}
