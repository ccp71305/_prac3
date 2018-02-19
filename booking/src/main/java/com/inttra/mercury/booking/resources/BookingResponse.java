package com.inttra.mercury.booking.resources;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class BookingResponse<T> {

    private T data;

    private String error;
    
    private String code;
    
    public BookingResponse(T data) {
    	this.data = data;
    }

}
