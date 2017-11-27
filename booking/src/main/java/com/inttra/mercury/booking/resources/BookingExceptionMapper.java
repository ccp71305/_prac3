package com.inttra.mercury.booking.resources;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;

import com.codahale.metrics.Meter;
import com.codahale.metrics.MetricRegistry;

public class BookingExceptionMapper<T extends Exception> implements ExceptionMapper<T> {

	private final Meter exceptions;
	
	private javax.ws.rs.core.Response.Status status;
	
    public BookingExceptionMapper(MetricRegistry metrics, javax.ws.rs.core.Response.Status status) {
        this.exceptions = metrics.meter(MetricRegistry.name(getClass(), "exceptions"));
        this.status = status;
    }
    
    @Override
    public Response toResponse(T e) { 
    	return genericToResponse(e, status);
    }
    
    public Response genericToResponse(T exception, javax.ws.rs.core.Response.Status status) {
        exceptions.mark();
        BookingResponse<Void> resp = new BookingResponse<Void>();
        resp.setError(exception.getMessage());
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(resp)
                .build();
    }

}
