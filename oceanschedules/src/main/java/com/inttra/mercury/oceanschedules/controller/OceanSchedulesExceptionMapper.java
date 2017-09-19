package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.controller.MercuryExceptionMapper;
import com.inttra.mercury.exception.MercurySecurityException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

/**
 * This class provides mapping of all mercury exceptions to proper http response types, enforcing
 * contract consistency across all mercury services. This class acts as a catch all to any
 * exceptions thrown in mercury applications
 */
@Provider
@Slf4j
public class OceanSchedulesExceptionMapper implements ExceptionMapper<Exception> {

    /**
     * This method handles exceptions that will map to a 400. If not found, it should return a null
     *
     * @param exception
     * @return
     */
    @Override
    public Response handleMercuryRequestException(MercuryUuidException exception) {
        MercuryOSRequestException mre = null;
        if (exception instanceof MercuryOSRequestException) {
            mre = (MercuryOSRequestException) exception;
        } else if (exception.getCause() instanceof MercuryOSRequestException) {
            mre = (MercuryOSRequestException) exception.getCause();
        }
        if (mre == null) {
            return null;
        }
        return Response.status(Response.Status.BAD_REQUEST).entity(
                buildExceptionRTO(mre)).build();
    }

    /**
     * This method handles exceptions that will map to a 500. If not found, it should return a null
     *
     * @param exception
     * @return
     */
    @Override
    public Response handleMercuryServiceException(MercuryUuidException exception) {
        MercuryOSServiceException mse = null;
        if (exception instanceof MercuryOSServiceException) {
            mse = (MercuryOSServiceException) exception;

        } else if (exception.getCause() instanceof MercuryOSServiceException) {
            mse = (MercuryOSServiceException) exception.getCause();
        }
        if (mse == null) {
            return null;
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
                buildExceptionRTO(mse)).build();
    }

    /**
     * This method handles exceptions that will map to a 401 or 403. If not found, it should return
     * a null
     *
     * @param exception
     * @return
     */
    @Override
    public Response handleMercurySecurityException(MercuryUuidException exception) {
        MercurySecurityException mse = null;
        if (exception instanceof MercurySecurityException) {
            mse = (MercurySecurityException) exception;

        } else if (exception.getCause() instanceof MercurySecurityException) {
            mse = (MercurySecurityException) exception.getCause();
        }
        if (mse == null) {
            return null;
        }
        if (mse.getErrorCode() == MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED.
                getErrorCode()) {
            return Response.status(Response.Status.UNAUTHORIZED).entity(
                    buildExceptionRTO(mse)).build();
        } else {
            return Response.status(Response.Status.FORBIDDEN).entity(
                    buildExceptionRTO(mse)).build();
        }
    }
}
