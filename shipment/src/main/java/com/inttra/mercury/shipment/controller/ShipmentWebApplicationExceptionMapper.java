package com.inttra.mercury.shipment.controller;

import com.google.common.collect.Sets;
import com.inttra.mercury.controller.ExceptionMapperHelper;
import com.inttra.mercury.exception.model.ExceptionResponse;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

/**
 * Puts error message to WebApplicationException's body.
 * Status codes remain the same as WebApplicationException is Jersey default exception.
 */
@Provider
@Slf4j
public class ShipmentWebApplicationExceptionMapper implements
        ExceptionMapper<WebApplicationException> {

    @Inject
    private HttpServletRequest httpServletRequest;

    @Override
    public Response toResponse(WebApplicationException exception) {
        String requestId = ExceptionMapperHelper.extractRequestId(httpServletRequest);
        int status = exception.getResponse().getStatus();
        ExceptionResponse exceptionResponse;
        switch (status) {
            case 401:
                exceptionResponse = new ExceptionResponse(requestId, 801,
                        Sets.newHashSet("User is unauthorized."));
                break;
            case 403:
                exceptionResponse = new ExceptionResponse(requestId, 803,
                        Sets.newHashSet("User is forbidden."));
                break;
            default:
                exceptionResponse = new ExceptionResponse(requestId, 0,
                        Sets.newHashSet(exception.getMessage()));
                break;
        }
        return Response.status(status).entity(
                exceptionResponse).build();
    }
}
