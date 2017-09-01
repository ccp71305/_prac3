package com.inttra.mercury.connections.validation;

import com.google.common.collect.ImmutableList;
import io.dropwizard.jersey.validation.ValidationErrorMessage;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Used for proper validation exception response mapping.
 */
@Provider
public class InputValidationExceptionMapper implements ExceptionMapper<InputValidationException> {
    private static final int UNPROCESSABLE_ENTITY_STATUS = 422;

    @Override
    public Response toResponse(InputValidationException exception) {
        ImmutableList<String> violations = ImmutableList.copyOf(exception.getViolations());
        return Response.status(UNPROCESSABLE_ENTITY_STATUS)
                .entity(new ValidationErrorMessage(violations))
                .build();
    }
}
