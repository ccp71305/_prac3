package com.inttra.mercury.exception;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import com.inttra.mercury.exception.model.ExceptionResponseRTO;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import com.inttra.mercury.resources.util.LanguageMapper;
import lombok.extern.slf4j.Slf4j;

/**
 *
 * This class provides mapping of all mercury exceptions to proper http response
 * types, enforcing contract consistency across all mercury services. This class
 * acts as a catch all to any exceptions thrown in mercury applications
 */
@Provider
@Slf4j
public class MercuryExceptionMapper implements ExceptionMapper<Exception> {

    @Context
    private HttpServletRequest httpServletRequest;

    @Override
    public Response toResponse(Exception exception) {
        log.error("Logging in MercuryExceptionMapper below:");
        log.error("mercuryException -> {0}", exception.getMessage());
        log.error("mercuryException -> {0}", exception.getClass());
        if (exception instanceof MercuryUuidException) {
            MercuryUuidException mercuryException = (MercuryUuidException) exception;
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(buildExceptionRTO(mercuryException)).build();
        } else if (exception.getCause() instanceof MercuryUuidException) {
            MercuryUuidException mercuryException = (MercuryUuidException) exception.getCause();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(buildExceptionRTO(mercuryException)).build();
        } //handle container exceptions turned off in yml config
        else {
            if (exception instanceof UnrecognizedPropertyException) {
                return Response.status(Response.Status.BAD_REQUEST).entity(buildExceptionRTO(new MercuryUuidException(0, "Invalid request payload"))).build();
            }
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(buildExceptionRTO(new MercuryUuidException(0, exception.getClass().getSimpleName()))).build();
        }
    }

    private ExceptionResponseRTO buildExceptionRTO(MercuryUuidException mercuryException) {
        String languageHeader = httpServletRequest.getHeader(HttpHeaderEnum.ACCEPT_LANGUAGE.getAttribute());
        Locale locale = Locale.ENGLISH;
        if (null != languageHeader) {
            Locale headerLocale = LanguageMapper.getLocale(languageHeader);
            if (null != headerLocale) {
                locale = headerLocale;
            }
        }
        return new ExceptionResponseRTO(mercuryException.getInterruptionId().toString(), String.valueOf(mercuryException.getErrorCode()), mercuryException.getLocalizedMessage(locale));
    }

}
