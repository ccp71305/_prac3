package com.inttra.mercury.controller;

import com.inttra.mercury.exception.InputValidationException;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.controller.MercuryExceptionMapper;
import io.dropwizard.jersey.validation.ValidationErrorMessage;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

/**
 * Used for proper validation exception response mapping.
 */
@Provider
public class NetworkServicesExceptionMapper extends MercuryExceptionMapper {

    private static final int UNPROCESSABLE_ENTITY_STATUS = 422;

    @Override
    public Response handleApplicationException(Exception exception) {
        if (exception instanceof InputValidationException) {
            InputValidationException inputValidationExcepion = (InputValidationException) exception;
            ImmutableList<String> violations = ImmutableList.copyOf(inputValidationExcepion.
                    getViolations());
            return Response.status(UNPROCESSABLE_ENTITY_STATUS)
                    .entity(new ValidationErrorMessage(violations))
                    .build();
        }
        return null;
    }
}
