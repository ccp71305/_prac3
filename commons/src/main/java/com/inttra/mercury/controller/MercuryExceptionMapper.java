package com.inttra.mercury.controller;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.exception.model.ExceptionResponse;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import com.inttra.mercury.resources.util.LanguageMapper;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;
import org.mockito.internal.util.collections.Sets;

/**
 * This class maps all exceptions to their proper http response codes. All default functionality is
 * baked into this class allowing for extension and overriding its methods for custom
 * implementations. This mapper will align all exception responses across mercury services.
 *
 */
@Provider
@Slf4j
public class MercuryExceptionMapper implements ExceptionMapper<Exception> {

    @Context
    private HttpServletRequest httpServletRequest;

    /**
     * This method should not be changed as it calls all necessary methods from this class. New
     * exception types can be handled by each application by overriding other methods in this class
     */
    @Override
    public final Response toResponse(Exception exception) {
        log.error("Logging in MercuryExceptionMapper:");
        log.error("mercuryException -> ", exception);
        Optional<Response> optionalResponse;
        if (exception instanceof MercuryUuidException) {
            MercuryUuidException mue = (MercuryUuidException) exception;
            if ((optionalResponse = handleMercuryRequestException(mue)).isPresent() ||
                    (optionalResponse = handleMercuryServiceException(mue)).isPresent() ||
                    (optionalResponse = handleMercurySecurityException(mue)).isPresent()) {
                return optionalResponse.get();
            }
        } else if (exception instanceof WebApplicationException) {
            WebApplicationException wae = (WebApplicationException) exception;
            if ((optionalResponse = handleWebApplicationException(wae)).isPresent()) {
                return optionalResponse.get();
            }
        } else if ((optionalResponse = handleApplicationException(exception)).isPresent()) {
            return optionalResponse.get();
        } else if ((optionalResponse = handleUnrecognizedPropertyException(exception)).isPresent()) {
            return optionalResponse.get();
        }
        return handleUnknownExceptionType(exception);
    }

    /**
     * This method can be overridden to handle application defined mercury request exceptions
     * (non-security related http 400 level) that extend the MercuryUuidException class
     */
    public Optional<Response> handleMercuryRequestException(MercuryUuidException exception) {
        return null;
    }

    /**
     * This method can be overridden to handle application defined mercury request exceptions (http
     * 500 level) that extend the MercuryUuidException class
     */
    public Optional<Response> handleMercuryServiceException(MercuryUuidException exception) {
        return null;
    }

    /**
     * This method can be overridden to handle application defined mercury security exceptions (http
     * 401 and 403 level) that extend the MercuryUuidException class.
     */
    public Optional<Response> handleMercurySecurityException(MercuryUuidException exception) {
        return null;
    }

    /**
     * This method can be overridden to handle custom exceptions defined by applications outside of
     * a MercuryUuidException. If this method is overridden, the implementation should subsequently
     * call the buildExceptionResponse() method in this class to conform to the unified payload
     * object which should be returned from all mercury services applications
     */
    public Optional<Response> handleApplicationException(Exception exception) {
        return null;
    }

    private Optional<Response> handleUnrecognizedPropertyException(Exception exception) {
        if (exception instanceof UnrecognizedPropertyException) {
            return Optional.ofNullable(Response.status(Response.Status.BAD_REQUEST).entity(
                    buildExceptionResponse(new MercuryUuidException(0, "Invalid request payload")))
                    .build());
        }
        return null;
    }

    private Response handleUnknownExceptionType(Exception exception) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
                buildExceptionResponse(new MercuryUuidException(0, exception.getClass()
                        .getSimpleName()))).build();
    }

    private Optional<Response> handleWebApplicationException(
            WebApplicationException webApplicationException) {
        Response response = null;
        int status = webApplicationException.getResponse().getStatus();
        if (status == Response.Status.UNAUTHORIZED.getStatusCode()) {
            response = Response.status(Response.Status.UNAUTHORIZED).entity(
                    buildExceptionResponse(webApplicationException)).build();
        } else if (status == Response.Status.FORBIDDEN.getStatusCode()) {
            response = Response.status(Response.Status.FORBIDDEN).entity(
                    buildExceptionResponse(webApplicationException)).build();
        } else if (status == Response.Status.BAD_REQUEST.getStatusCode()) {
            response = Response.status(Response.Status.BAD_REQUEST).entity(
                    buildExceptionResponse(webApplicationException)).build();
        } else if (status == Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) {
            response = Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
                    buildExceptionResponse(webApplicationException)).build();
        }
        return Optional.ofNullable(response);
    }

    protected final ExceptionResponse buildExceptionResponse(Exception exception) {
        String languageHeader = httpServletRequest.getHeader(HttpHeaderEnum.ACCEPT_LANGUAGE.
                getAttribute());
        Locale locale = Locale.ENGLISH;
        if (languageHeader != null) {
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
        if (exception instanceof MercuryUuidException) {
            MercuryUuidException mercuryException = (MercuryUuidException) exception;
            return new ExceptionResponse(xRequestIdHeader, String.valueOf(mercuryException.
                    getErrorCode()), Sets.newSet(mercuryException.getLocalizedMessage(locale)));
        } else {
            return new ExceptionResponse(xRequestIdHeader, "0", Sets.newSet(exception.
                    getMessage()));
        }
    }
}
