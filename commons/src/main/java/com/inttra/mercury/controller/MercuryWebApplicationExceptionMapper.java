package com.inttra.mercury.controller;

import com.google.common.collect.Sets;
import com.inttra.mercury.exception.model.ExceptionResponse;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.UUID;

/**
 * This class maps WebApplicationException to the proper http response codes
 *
 */
@Provider
@Slf4j
public class MercuryWebApplicationExceptionMapper implements
        ExceptionMapper<WebApplicationException> {

    @Override
    public Response toResponse(WebApplicationException exception) {
        int status = exception.getResponse().getStatus();
        ExceptionResponse exceptionResponse = new ExceptionResponse(UUID.randomUUID().toString(), 0,
                Sets.newHashSet(exception.getMessage()));
        if (status == Response.Status.UNAUTHORIZED.getStatusCode() ||
                status == Response.Status.FORBIDDEN.getStatusCode() ||
                status == Response.Status.BAD_REQUEST.getStatusCode()) {
            return Response.status(status).entity(
                    exceptionResponse).build();
        } else {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
                    exceptionResponse).build();
        }
    }
}
