package com.inttra.mercury.shipment.exception;

import com.inttra.mercury.exception.model.ExceptionResponse;
import java.util.Set;

/**
 *
 *
 */
public class OSExceptionResponse extends ExceptionResponse {

    public OSExceptionResponse(String uuid, int errorCode, Set<String> errorMessage) {
        super(uuid, errorCode, errorMessage);
    }

}
