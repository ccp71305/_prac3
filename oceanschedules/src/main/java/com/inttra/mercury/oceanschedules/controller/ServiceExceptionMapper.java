package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.controller.ExceptionMapperHelper;
import com.google.common.collect.Sets;
import com.inttra.mercury.exception.model.ExceptionResponse;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Locale;

/**
 * This class maps OceanSchedulesServiceException to an http 500 response code.
 */
@Provider
@Slf4j
public class ServiceExceptionMapper implements ExceptionMapper<MercuryOSServiceException> {

    @Context
    private HttpServletRequest httpServletRequest;

    @Override
    public Response toResponse(MercuryOSServiceException exception) {
        String requestId = ExceptionMapperHelper.extractRequestId(httpServletRequest);
        Locale locale = ExceptionMapperHelper.extractRequestLocale(httpServletRequest);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
                new ExceptionResponse(requestId, exception.getErrorCode(), Sets.newHashSet(exception.getLocalizedMessage(
                        locale)))).build();
    }
}
