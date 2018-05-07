package com.inttra.mercury.booking.resources;

import java.util.List;
import java.util.stream.Collectors;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.inttra.mercury.booking.exceptions.CodedException;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;

import lombok.AllArgsConstructor;
import lombok.Data;

public abstract class BookingExceptionMapper<T extends Exception> implements ExceptionMapper<T> {

	/**
	 * Catch-all for uncoded processing failures.
	 */
	public static final String CODE_000200 = "000200";
	
	@Data
	@AllArgsConstructor
	@JsonInclude(Include.NON_NULL)
	private final class BookingExceptionResponse {
		private String code;
		private String message;
		private BookingExceptionResponse(T exception) {
			if (exception.getMessage() != null) {
				this.message = exception.getMessage();
			}
			else {
				this.message = String.valueOf(exception);
			}
	    	if (exception instanceof CodedException) {
	    		this.code = ((CodedException)exception).getCode();
	    	}
	    	else {
	    		this.code = CODE_000200;
	    	}
		}
	}
	
    public Response genericToResponse(T exception, int status) {
    	List<BookingExceptionResponse> single = CollectionSupport.list(new BookingExceptionResponse(exception));
        return Response.status(status).type(MediaType.APPLICATION_JSON_TYPE).entity(single).build();
    }
    
    public Response validationErrorsToResponse(List<ValidationError> validationErrors, int status) {
    	List<BookingExceptionResponse> multi = validationErrors.stream()
    			.map(x -> new BookingExceptionResponse(x.getCode(), x.getMessage()))
    			.collect(Collectors.toList());
        return Response.status(status).type(MediaType.APPLICATION_JSON_TYPE).entity(multi).build();
    }
    
}
