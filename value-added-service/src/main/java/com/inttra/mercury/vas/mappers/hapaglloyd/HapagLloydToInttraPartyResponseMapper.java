package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLlyodContractPartyResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;

import javax.ws.rs.core.Response;
import java.util.UUID;

public class HapagLloydToInttraPartyResponseMapper {

    private static final String X_GLOBAL_TRANSACTION_ID = "X-Global-Transaction-ID";

    public PartyResponse mapResponse(HapagLlyodContractPartyResponse hapagLloydResponse, Response response,
                                     String contractOrTariffNumber) {

        PartyResponse partyResponse = PartyResponse.builder().build();
        if (null != hapagLloydResponse) {

            if (null != hapagLloydResponse.getContractPartyIdentifier()) {
                String partyIdentifier = null;
                if (null != hapagLloydResponse.getContractPartyIdentifier().getName() && null != hapagLloydResponse.getContractPartyIdentifier().getSupplement()) {
                    partyIdentifier = hapagLloydResponse.getContractPartyIdentifier().getName() + "-" + hapagLloydResponse.getContractPartyIdentifier().getSupplement();
                }
                partyResponse.setContractPartyIdentificator(partyIdentifier);
            }

            partyResponse.setContractPartyShortName(hapagLloydResponse.getContractPartyShortName());
            partyResponse.setValidityOfContract(hapagLloydResponse.getValidityOfContract());
            partyResponse.setContractOrTariffNumber(contractOrTariffNumber);
            partyResponse.setCarrierUniqueResponseId(String.valueOf(
                    response.getHeaders().getFirst(X_GLOBAL_TRANSACTION_ID)));
            partyResponse.setId(UUID.randomUUID().toString());
        }

        return partyResponse;
    }
}
