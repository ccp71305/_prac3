package com.inttra.mercury.vas.validators;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;

import jakarta.ws.rs.WebApplicationException;

/**
 * Validates INTTRA VAS Request based on carrier request requirements
 */
public interface InttraValueAddedServiceRequestValidation {
    void validate(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor) throws WebApplicationException;
}
