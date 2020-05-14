package com.inttra.mercury.vas.client;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.VasRequest;

import javax.ws.rs.WebApplicationException;

/**
 * Validates INTTRA VAS Request based on carrier request requirements
 */
public interface InttraVasRequestValidation {
    void validate(VasRequest inttraVasRequest, InttraPrincipal actor)  throws WebApplicationException;
    default String writeLine(String message) {
        return (message != null) ? message.concat("\n") : "";
    }
}
