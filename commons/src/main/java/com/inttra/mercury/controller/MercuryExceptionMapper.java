package com.inttra.mercury.controller;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.exception.model.ExceptionResponseRTO;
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
            if ((optionalResponse = Optional.ofNullable(handleMercuryRequestException(
                    (MercuryUuidException) exception))).isPresent()) {
                return optionalResponse.get();
            } else if ((optionalResponse = Optional.ofNullable(handleMercuryServiceException(
                    (MercuryUuidException) exception))).isPresent()) {
                return optionalResponse.get();
            } else if ((optionalResponse = Optional.ofNullable(handleMercurySecurityException(
                    (MercuryUuidException) exception))).isPresent()) {
                return optionalResponse.get();
            }
        } else if (exception instanceof WebApplicationException) {
            if ((optionalResponse = Optional.ofNullable(handleWebApplicationException(
                    (WebApplicationException) exception))).isPresent()) {
                return optionalResponse.get();
            }
        } else if ((optionalResponse = Optional.ofNullable(handleApplicationException(
                exception))).isPresent()) {
            return optionalResponse.get();
        } else if ((optionalResponse = Optional.ofNullable(handleUnrecognizedPropertyException(
                exception))).isPresent()) {
            return optionalResponse.get();
        }
        return handleUnknownExceptionType(exception);
    }

    /**
     * This method can be overridden to handle application defined mercury request exceptions
     * (non-security related http 400 level) that extend the MercuryUuidException class
     */
    public Response handleMercuryRequestException(MercuryUuidException exception) {
        return null;
    }

    /**
     * This method can be overridden to handle application defined mercury request exceptions (http
     * 500 level) that extend the MercuryUuidException class
     */
    public Response handleMercuryServiceException(MercuryUuidException exception) {
        return null;
    }

    /**
     * This method can be overridden to handle application defined mercury security exceptions (http
     * 401 and 403 level) that extend the MercuryUuidException class.
     */
    public Response handleMercurySecurityException(MercuryUuidException exception) {
        return null;
    }

    /**
     * This method can be overridden to handle custom exceptions defined by applications outside of
     * a MercuryUuidException. If this method is overridden, the implementation should subsequently
     * call the buildExceptionRTO() method in this class to conform to the unified payload object
     * which should be returned from all mercury services applications
     */
    public Response handleApplicationException(Exception exception) {
        return null;
    }

    private Response handleUnrecognizedPropertyException(Exception exception) {
        if (exception instanceof UnrecognizedPropertyException) {
            return Response.status(Response.Status.BAD_REQUEST).entity(
                    buildExceptionRTO(
                            new MercuryUuidException(0, "Invalid request payload"))).build();
        }
        return null;
    }

    private Response handleUnknownExceptionType(Exception exception) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(buildExceptionRTO(
                new MercuryUuidException(0, exception.getClass().getSimpleName()))).build();
    }

    private Response handleWebApplicationException(WebApplicationException webApplicationException) {
        int status = webApplicationException.getResponse().getStatus();
        if (status == Response.Status.UNAUTHORIZED.getStatusCode()) {
            return Response.status(Response.Status.UNAUTHORIZED).entity(
                    buildExceptionRTO(webApplicationException)).build();
        } else if (status == Response.Status.FORBIDDEN.getStatusCode()) {
            return Response.status(Response.Status.FORBIDDEN).entity(
                    buildExceptionRTO(webApplicationException)).build();
        } else if (status == Response.Status.BAD_REQUEST.getStatusCode()) {
            return Response.status(Response.Status.BAD_REQUEST).entity(
                    buildExceptionRTO(webApplicationException)).build();
        } else if (status == Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
                    buildExceptionRTO(webApplicationException)).build();
        }
        return null;
    }

    protected final ExceptionResponseRTO buildExceptionRTO(Exception exception) {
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
            return new ExceptionResponseRTO(xRequestIdHeader, String.valueOf(mercuryException.
                    getErrorCode()), Sets.newSet(mercuryException.getLocalizedMessage(locale)));
        } else {
            return new ExceptionResponseRTO(xRequestIdHeader, "0", Sets.newSet(exception.
                    getMessage()));
        }
    }
}
