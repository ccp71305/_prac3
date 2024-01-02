package com.inttra.mercury.exception;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.connections.exceptions.InputValidationException;
import com.inttra.mercury.controller.ExceptionMapperHelper;
import com.inttra.mercury.exception.model.ExceptionResponse;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Used for proper validation exception response mapping.
 */
@Provider
public class InputValidationExceptionMapper implements ExceptionMapper<InputValidationException> {

    private static final int UNPROCESSABLE_ENTITY_STATUS = 422;

    @Inject
    private HttpServletRequest httpServletRequest;

    @Override
    public Response toResponse(InputValidationException exception) {
        String xRequestId = ExceptionMapperHelper.extractRequestId(httpServletRequest);
        InputValidationException inputValidationExcepion = (InputValidationException) exception;
        ImmutableSet<String> violations = ImmutableSet.copyOf(inputValidationExcepion.
                getViolations());
        return Response.status(UNPROCESSABLE_ENTITY_STATUS)
                .entity(new ExceptionResponse(xRequestId, 0, violations))
                .build();
    }
}
