package com.inttra.mercury.booking.exceptions;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import lombok.Getter;
import org.apache.commons.lang.exception.ExceptionUtils;

import javax.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;
import java.util.stream.Collectors;

/**
 *
 */
@Getter
@JsonSerialize(using = InternalException.InternalExceptionSerializer.class)
public class InternalException extends RuntimeException {
    public static final String EXCEPTION = "Exception";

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

    public MultivaluedHashMap<String, ValidationMessage> parseErrors() {

        MultivaluedHashMap<String, ValidationMessage> errors = new MultivaluedHashMap<>();


        ValidationMessage validationMessage = ValidationMessage.builder().
                message(super.getMessage()).
                messageType(ValidationType.ERROR.getValidationType()).
                messageCode(EXCEPTION).
                build();
        errors.add(EXCEPTION, validationMessage);
        return errors;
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
                    MultivaluedHashMap<String, ValidationMessage> errors = ((StructuralValidationException)value.getException()).parseErrors();
                    gen.writeObjectFieldStart("structural-errors");
                    for (String key : errors.keySet()) {
                        gen.writeArrayFieldStart(key);
                        gen.writeString(String.join(",", errors.get(key).stream().filter(x -> x!= null).map(o -> o.getMessage()).collect(Collectors.toList())));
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

