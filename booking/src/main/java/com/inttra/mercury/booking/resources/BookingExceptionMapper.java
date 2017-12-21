package com.inttra.mercury.booking.resources;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;

public abstract class BookingExceptionMapper<T extends Exception> implements ExceptionMapper<T> {

    public Response genericToResponse(T exception, javax.ws.rs.core.Response.Status status) {
        BookingResponse<Void> resp = new BookingResponse<Void>();
        resp.setError(exception.getMessage());
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(resp)
                .build();
    }

}
