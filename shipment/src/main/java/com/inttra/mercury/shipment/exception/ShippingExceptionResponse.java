package com.inttra.mercury.shipment.exception;

import com.inttra.mercury.exception.model.ExceptionResponse;
import java.util.Set;

/**
 *
 *
 */
public class ShippingExceptionResponse extends ExceptionResponse {

    public ShippingExceptionResponse(String uuid, int errorCode, Set<String> errorMessages) {
        super(uuid, errorCode, errorMessages);
    }

}
