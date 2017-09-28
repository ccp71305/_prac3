package com.inttra.mercury.exception;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.connections.exceptions.InputValidationException;
import com.inttra.mercury.exception.model.ExceptionResponse;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.UUID;

/**
 * Used for proper validation exception response mapping.
 */
@Provider
public class InputValidationExceptionMapper implements ExceptionMapper<InputValidationException> {

    private static final int UNPROCESSABLE_ENTITY_STATUS = 422;

    @Override
    public Response toResponse(InputValidationException exception) {
        InputValidationException inputValidationExcepion = (InputValidationException) exception;
        ImmutableSet<String> violations = ImmutableSet.copyOf(inputValidationExcepion.
                getViolations());
        return Response.status(UNPROCESSABLE_ENTITY_STATUS)
                .entity(new ExceptionResponse(UUID.randomUUID().toString(), 0, violations))
                .build();
    }
}
