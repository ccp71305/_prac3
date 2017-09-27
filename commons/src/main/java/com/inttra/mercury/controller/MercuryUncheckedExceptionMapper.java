package com.inttra.mercury.controller;

import com.google.common.collect.Sets;
import com.inttra.mercury.exception.model.ExceptionResponse;
import java.util.UUID;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

/**
 * This class maps all unchecked exceptions to an http 500 response code.
 */
@Provider
@Slf4j
public class MercuryUncheckedExceptionMapper implements ExceptionMapper<Exception> {

    /**
     * This method builds the ExceptionResponse for all mercury unchecked exception
     */
    @Override
    public final Response toResponse(Exception exception) {
        log.error("Logging in MercuryExceptionMapper:");
        log.error("mercuryException -> ", exception);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
                new ExceptionResponse(UUID.randomUUID().toString(), 0, Sets.newHashSet(exception.
                        getClass().getSimpleName()))).build();
    }
}
