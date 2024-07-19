package com.inttra.mercury.booking.resources;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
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
		private BookingExceptionResponse(T exception, String code) {
			this(code, exception.getMessage() != null ? exception.getMessage() : String.valueOf(exception));
		}
	}
	
    public Response genericToResponse(T exception, String code, int status) {
    	List<BookingExceptionResponse> single = CollectionSupport.list(new BookingExceptionResponse(exception, code));
        return Response.status(status).type(MediaType.APPLICATION_JSON_TYPE).entity(single).build();
    }

    @SuppressWarnings("rawtypes")
	public Response validationErrorsToResponse(List<ValidationError> validationErrors, int status) {
    	List<BookingExceptionResponse> multi = validationErrors.stream()
    			.map(x -> new BookingExceptionResponse(x.getCode(), x.getMessage()))
    			.collect(Collectors.toList());
        return Response.status(status).type(MediaType.APPLICATION_JSON_TYPE).entity(multi).build();
    }
    
}
