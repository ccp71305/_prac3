package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.controller.ExceptionMapperHelper;
import com.google.common.collect.Sets;
import com.inttra.mercury.exception.MercurySecurityException;
import com.inttra.mercury.exception.MercurySecurityException.MER_SEC_EX;
import com.inttra.mercury.exception.model.ExceptionResponse;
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
public class SecurityExceptionMapper implements ExceptionMapper<MercurySecurityException> {

    @Context
    private HttpServletRequest httpServletRequest;

    @Override
    public Response toResponse(MercurySecurityException exception) {
        String requestId = ExceptionMapperHelper.extractRequestId(httpServletRequest);
        Locale locale = ExceptionMapperHelper.extractRequestLocale(httpServletRequest);
        ExceptionResponse exceptionResponse = new ExceptionResponse(requestId, exception.getErrorCode(), Sets.newHashSet(
                exception.getLocalizedMessage(locale)));
        if (exception.getErrorCode() == MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED.getErrorCode()) {
            return Response.status(Response.Status.UNAUTHORIZED).entity(
                    exceptionResponse).build();
        } else {
            return Response.status(Response.Status.FORBIDDEN).entity(
                    exceptionResponse).build();
        }
    }
}
