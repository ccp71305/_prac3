package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

@Slf4j
public class NumberDeserializer extends StdDeserializer {

    static final String ERROR_444444 = "444444";
    private static final MessageSupport messages = new MessageSupport("ValidationSupport");

    @Getter
    private List<ValidationError> errors;

    public NumberDeserializer(Class<?> clazz, List<ValidationError> errors) {
        super(clazz);
        this.errors = errors;
    }

    @Override
    public Object deserialize(JsonParser parser, DeserializationContext deserializationContext) throws IOException {
        String input = parser.getValueAsString();
        boolean isError = false;
        Object parsedValue = null;
        if (_valueClass == Integer.class || "int".equalsIgnoreCase(_valueClass.getName())) {
            try {
                 parsedValue = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                isError = true;
            }
        } else if (_valueClass == Double.class || "double".equalsIgnoreCase(_valueClass.getName())) {
            try {
                parsedValue = Double.parseDouble(input);
            } catch (NumberFormatException e) {
                isError = true;
            }
        } else if (_valueClass == Long.class || "long".equalsIgnoreCase(_valueClass.getName())) {
            try {
                parsedValue = Long.parseLong(input);
            } catch (NumberFormatException e) {
                isError = true;
            }
        } else
        {
            return deserialize(parser, deserializationContext);
        }

        if (isError) {

            ValidationError error = ValidationError.builder(messages, ERROR_444444)
                    .invalidFieldName("int".equals(_valueClass.getSimpleName())? "Integer" : _valueClass.getSimpleName())
                    .invalidFieldValue(input)
                    .build();
            error.setMessage(error.calcDefaultMessage());
            errors.add(error);
        }

        return parsedValue;
    }
}