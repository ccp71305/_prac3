package com.inttra.mercury.vas.validators;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;

import jakarta.ws.rs.WebApplicationException;

/**
 * Validates INTTRA Routing Request to Carriers
 */
public interface InttraRoutingRequestValidation {

    int UNLOC_LENGTH = 5;

    int SCAC_CODE_LENGTH = 4;

    Boolean MANDATORY_FIELD = true;

    Boolean OPTIONAL_FIELD = false;

    void validate(RoutingsRequest request, InttraPrincipal actor) throws WebApplicationException;
}
