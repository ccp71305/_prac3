package com.inttra.mercury.booking.inbound.confirmation.validation;


import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@NoArgsConstructor
@Data
@AllArgsConstructor
@Builder
public class RawFieldValidations {
    private ObjectMapper mapper;
    private String responseString;
    private Class clazz;

    static final String ERROR_333333 = "333333";
    static final String ERROR_444444 = "444444";
    private static final MessageSupport messages = new MessageSupport("ValidationSupport");

    public RawFieldValidations(String responseString, Class clazz) {
        this.responseString = responseString;
        this.clazz = clazz;
    }

    public BookingValidationException validator() throws IOException {
        List<ValidationError> errors = new ArrayList<>();

        if (clazz == ConfirmPendingMessage.class) {
            HashMap<String, Class> fieldsMap = new HashMap<>();
            List<Field> confirmPendingFields =
                    Arrays.stream(ConfirmPendingMessage.class.getDeclaredFields())
                            .filter(field -> field.getType().isEnum() || field.getType() == Integer.class)
                            // To do - recursively get all enums and integer types form sub classes
                            .collect(Collectors.toList());
            confirmPendingFields.forEach(field ->
                    fieldsMap.put(field.getName(), field.getType()));

            JsonFactory factory = new JsonFactory();
            JsonParser parser = factory.createParser(responseString);
            while (!parser.isClosed()) {
                JsonToken jsonToken = parser.nextToken();
                if (JsonToken.VALUE_STRING.equals(jsonToken)) {
                    String fieldName = parser.getCurrentName();
                    if (fieldsMap.containsKey(fieldName)) {
                        String fieldValue = parser.getValueAsString();
                        validateField(fieldName, fieldValue, fieldsMap.get(fieldName), errors);
                    }
                }
            }
        }
        return new BookingValidationException(responseString, errors, null, null);
    }

    private void validateField(String fieldName, String fieldValue, Class clazz, List<ValidationError> errors) {
        if (clazz.isEnum()) {
            List<Object> validEnumValues = Arrays.stream(clazz.getEnumConstants()).collect(Collectors.toList());
            if (!validEnumValues.contains(fieldValue)) {
                errors.add(ValidationError.builder(messages, ERROR_333333)
                        .invalidFieldName(clazz.getName())
                        .invalidFieldValue(fieldValue)
                        .build());
            }
        }

        if (clazz == Integer.class) {
            if (!isInt(fieldValue)) {
                errors.add(ValidationError.builder(messages, ERROR_444444)
                        .invalidFieldName(fieldName)
                        .invalidFieldValue(fieldValue)
                        .build());
            }
        }
    }
    private static boolean isInt(String s) {
        try {
            int i = Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
