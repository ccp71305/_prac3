package com.inttra.mercury.oceanschedules.controller;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.exception.model.ExceptionResponseRTO;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.exception.MercurySecurityException;
import com.inttra.mercury.oceanschedules.exception.MercurySecurityException.MER_SEC_EX;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import com.inttra.mercury.resources.util.LanguageMapper;
import java.util.Locale;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

/**
 *
 * This class provides mapping of all mercury exceptions to proper http response types, enforcing
 * contract consistency across all mercury services. This class acts as a catch all to any
 * exceptions thrown in mercury applications
 */
@Provider
@Slf4j
public class OceanSchedulesExceptionMapper implements ExceptionMapper<Exception> {

    @Context
    private HttpServletRequest httpServletRequest;

    @Override
    public Response toResponse(Exception exception) {
        log.error("Logging in MercuryExceptionMapper:");
        log.error("mercuryException -> ", exception);

        if (exception instanceof MercuryOSServiceException) {
            MercuryOSServiceException mse = (MercuryOSServiceException) exception;
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(buildExceptionRTO(
                    mse)).build();
        } else if (exception.getCause() instanceof MercuryOSServiceException) {
            MercuryOSServiceException mse = (MercuryOSServiceException) exception.getCause();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(buildExceptionRTO(
                    mse)).build();
        } else if (exception instanceof MercuryOSRequestException) {
            MercuryOSRequestException mre = (MercuryOSRequestException) exception;
            return Response.status(Response.Status.BAD_REQUEST).entity(buildExceptionRTO(mre)).
                    build();
        } else if (exception.getCause() instanceof MercuryOSRequestException) {
            MercuryOSRequestException mre = (MercuryOSRequestException) exception.getCause();
            return Response.status(Response.Status.BAD_REQUEST).entity(buildExceptionRTO(mre)).
                    build();
        } else if (exception instanceof MercurySecurityException) {
            return securityExceptionResponse((MercurySecurityException) exception);
        } else if (exception.getCause() instanceof MercurySecurityException) {
            return securityExceptionResponse((MercurySecurityException) exception.getCause());
        } else {
            if (exception instanceof UnrecognizedPropertyException) {
                return Response.status(Response.Status.BAD_REQUEST).entity(buildExceptionRTO(
                        new MercuryUuidException(0, "Invalid request payload"))).build();
            }
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(buildExceptionRTO(
                    new MercuryUuidException(0, exception.getClass().getSimpleName()))).build();
        }
    }

    private ExceptionResponseRTO buildExceptionRTO(MercuryUuidException mercuryException) {
        String languageHeader = httpServletRequest.getHeader(HttpHeaderEnum.ACCEPT_LANGUAGE.
                getAttribute());
        Locale locale = Locale.ENGLISH;
        if (null != languageHeader) {
            Locale headerLocale = LanguageMapper.getLocale(languageHeader);
            if (null != headerLocale) {
                locale = headerLocale;
            }
        }
        String xRequestIdHeader = httpServletRequest.getHeader(HttpHeaderEnum.X_REQUEST_ID.
                getAttribute());
        if (xRequestIdHeader == null) {
            xRequestIdHeader = UUID.randomUUID().toString();
        }
        return new ExceptionResponseRTO(xRequestIdHeader, String.valueOf(mercuryException.
                getErrorCode()), mercuryException.getLocalizedMessage(locale));
    }

    private Response securityExceptionResponse(MercurySecurityException mse) {
        if (mse.getErrorCode() ==
                MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED.getErrorCode()) {
            return Response.status(Response.Status.UNAUTHORIZED).entity(buildExceptionRTO(mse)).
                    build();
        } else {
            return Response.status(Response.Status.FORBIDDEN).entity(buildExceptionRTO(mse)).
                    build();
        }
    }

}
