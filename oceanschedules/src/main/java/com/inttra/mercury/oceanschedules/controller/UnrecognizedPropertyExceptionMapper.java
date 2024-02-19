package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.controller.ExceptionMapperHelper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.google.common.collect.Sets;
import com.inttra.mercury.exception.model.ExceptionResponse;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * This class maps all UnrecognizedPropertyExceptions to an http 400 response code.
 *
 */
@Provider
@Slf4j
public class UnrecognizedPropertyExceptionMapper implements
        ExceptionMapper<UnrecognizedPropertyException> {

    @Context
    private HttpServletRequest httpServletRequest;

    @Override
    public Response toResponse(UnrecognizedPropertyException exception) {
        String requestId = ExceptionMapperHelper.extractRequestId(httpServletRequest);
        return Response.status(Response.Status.BAD_REQUEST).entity(
                new ExceptionResponse(requestId, 0, Sets.newHashSet(exception.getClass()
                        .getSimpleName()))).build();
    }
}
