package com.inttra.mercury.vas.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import org.apache.commons.lang3.StringUtils;

public class RealTimeVesslVisibilityClientService {

    public static final int SCAC_CODE_LENGTH = 4;

    public PartyResponse getContractParties(String scac, String contractOrTariffNumber, InttraPrincipal actor) {

        PartyResponse response = null;
        if (!isValidSCAC(scac) && !isValidContractORTariffNumber(contractOrTariffNumber)){
            response = PartyResponse.builder().errorResponse(ErrorResponse.builder().status(400).description("Invalid SCAC or Contract Number").build()).build();
        } else {
            //ExternalValueAddedServiceClient valueAddedServiceClient = getClientByScacCode(valueAddedServiceRequest.getScacCode());
        }
        return response;
    }

    private static boolean isValidSCAC(String scacCode){
       return scacCode != null && scacCode.trim().length() != SCAC_CODE_LENGTH && !StringUtils.containsWhitespace(scacCode.trim());
    }

    private static boolean isValidContractORTariffNumber(String contractOrTarfiffNumber){
        return contractOrTarfiffNumber != null && contractOrTarfiffNumber.trim().length() >0;
    }


}
