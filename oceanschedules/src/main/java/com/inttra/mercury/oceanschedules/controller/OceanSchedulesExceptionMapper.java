package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.controller.MercuryExceptionMapper;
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
}
