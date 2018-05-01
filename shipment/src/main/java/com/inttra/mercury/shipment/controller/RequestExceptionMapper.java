package com.inttra.mercury.shipment.controller;

import com.google.common.collect.Sets;
import com.inttra.mercury.controller.ExceptionMapperHelper;
import com.inttra.mercury.exception.model.ExceptionResponse;
import com.inttra.mercury.shipment.exception.ShipmentRequestException;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

/**
 * This class maps OceanSchedulesRequestException to an http 400 response code.
 */
@Provider
@Slf4j
public class RequestExceptionMapper implements ExceptionMapper<ShipmentRequestException> {

    @Context
    private HttpServletRequest httpServletRequest;

    @Override
    public Response toResponse(ShipmentRequestException exception) {
        String requestId = ExceptionMapperHelper.extractRequestId(httpServletRequest);
        Locale locale = ExceptionMapperHelper.extractRequestLocale(httpServletRequest);
        return Response.status(Response.Status.BAD_REQUEST).entity(
                new ExceptionResponse(requestId, exception.getErrorCode(), Sets.newHashSet(exception.getLocalizedMessage(
                        locale)))).build();
    }
}
