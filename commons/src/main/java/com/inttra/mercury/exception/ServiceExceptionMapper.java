package com.inttra.mercury.exception;

import com.inttra.mercury.exception.model.ExceptionResponse;
import lombok.AllArgsConstructor;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import java.util.Collections;
import java.util.UUID;

/**
 * Generic Service ExceptionMapper to custom map exception classes.
 * Note: This class needs to be abstract for implementation to work.
 * @param <T>
 */
@AllArgsConstructor
public abstract class ServiceExceptionMapper <T extends Exception> implements ExceptionMapper<T> {

    private Response.Status responseStatus;
    private int errorCode;

    public Response genericToResponse(T exception) {
        return Response.status(responseStatus).entity(new ExceptionResponse(UUID.randomUUID().toString(),
                errorCode,
                Collections.singleton(exception.getMessage())))
                .build();
    }
}
