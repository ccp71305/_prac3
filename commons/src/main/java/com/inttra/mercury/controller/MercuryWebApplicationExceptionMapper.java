package com.inttra.mercury.controller;

import com.google.common.collect.Sets;
import com.inttra.mercury.exception.model.ExceptionResponse;
import java.util.UUID;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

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
        if (status == Response.Status.UNAUTHORIZED.getStatusCode()) {
            return Response.status(Response.Status.UNAUTHORIZED).entity(
                    exceptionResponse).build();
        } else if (status == Response.Status.FORBIDDEN.getStatusCode()) {
            return Response.status(Response.Status.FORBIDDEN).entity(
                    exceptionResponse).build();
        } else if (status == Response.Status.BAD_REQUEST.getStatusCode()) {
            return Response.status(Response.Status.BAD_REQUEST).entity(
                    exceptionResponse).build();
        } else {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
                    exceptionResponse).build();
        }
    }
}
