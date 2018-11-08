package com.inttra.mercury.booking.exceptions;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.inttra.mercury.booking.model.Contract;
import lombok.Getter;
import org.apache.commons.lang.exception.ExceptionUtils;

import javax.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;

/**
 *
 */
@Getter
@JsonSerialize(using = InternalException.InternalExceptionSerializer.class)
public class InternalException extends RuntimeException {

    private Throwable exception;
    private Contract contract;

    public InternalException(String message) {
        super(message);
    }

    public InternalException(String message, Throwable exception) {
        super(message);
        this.exception = exception;
    }
    
    public InternalException(String message, Throwable exception, Contract contract) {
        super(message);
        this.exception = exception;
        this.contract = contract;
    }
    
    
    public static class InternalExceptionSerializer extends StdSerializer<InternalException> {

        public InternalExceptionSerializer() {
            super(InternalException.class);
        }
        
        protected InternalExceptionSerializer(Class<InternalException> t) {
            super(t);
        }

        @Override
        public void serialize(InternalException value, JsonGenerator gen, SerializerProvider provider) throws IOException {
            gen.writeStartObject();
            gen.writeStringField("message", value.getMessage());
            if (value.getException() != null) {
                if (value.getException() instanceof StructuralValidationException) {
                    MultivaluedHashMap<String, String> errors = ((StructuralValidationException)value.getException()).parseErrors();
                    gen.writeObjectFieldStart("structural-errors");
                    for (String key : errors.keySet()) {
                        gen.writeArrayFieldStart(key);
                        gen.writeString(String.join(",", errors.get(key)));
                        gen.writeEndArray();
                    }
                    gen.writeEndObject();
                } else {
                    gen.writeStringField("exception-message", value.getException().getMessage());
                    gen.writeStringField("exception", ExceptionUtils.getFullStackTrace(value.getException()));

                }
            }
            gen.writeEndObject();
        }
    }
}

