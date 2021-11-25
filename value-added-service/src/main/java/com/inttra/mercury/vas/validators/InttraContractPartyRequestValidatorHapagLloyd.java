package com.inttra.mercury.vas.validators;

import com.inttra.mercury.auth.model.InttraPrincipal;

import javax.ws.rs.WebApplicationException;

public class InttraContractPartyRequestValidatorHapagLloyd implements  InttraContractPartyRequestValidation{

    @Override
    public void validate(String scac, String contractOrTariffNumber, InttraPrincipal actor) throws WebApplicationException {

    }
}
