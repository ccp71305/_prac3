package com.inttra.mercury.vas.validators;

import com.inttra.mercury.auth.model.InttraPrincipal;

import jakarta.ws.rs.WebApplicationException;

/**
 * Validates INTTRA Contract Party Request to Carriers
 */
public interface InttraContractPartyRequestValidation {

    int SCAC_CODE_LENGTH = 4;

    void validate(String scac, String contractOrTariffNumber, InttraPrincipal actor) throws WebApplicationException;
}
