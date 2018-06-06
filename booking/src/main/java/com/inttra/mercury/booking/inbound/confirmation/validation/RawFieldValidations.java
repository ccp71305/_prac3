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
import org.apache.commons.lang3.EnumUtils;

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
            HashMap<String, List<HashMap<String, Class<? extends Enum<?>>>>> enumFieldsMap;
            enumFieldsMap = ConfirmPendingFieldsMap.getEnumMap();
            HashMap<String, Class> numberFieldsMap;
            numberFieldsMap = ConfirmPendingFieldsMap.getNumberMap();
            JsonFactory factory = new JsonFactory();
            JsonParser parser = factory.createParser(responseString);
            while (!parser.isClosed()) {
                JsonToken jsonToken = parser.nextToken();
                if (JsonToken.VALUE_STRING.equals(jsonToken)) {
                    String fieldName = parser.getCurrentName();
                    String fieldValue = parser.getValueAsString();

                    Object parentName = null;
                    if (enumFieldsMap.containsKey(fieldName)) {
                        if (enumFieldsMap.get(fieldName).size() > 1) {
                            if (parser.getParsingContext().getParent().inArray())
                            {
                                parentName = parser.getParsingContext().getParent().getParent().getCurrentName();
                            }
                            else {
                                parentName = parser.getParsingContext().getParent().getCurrentName();
                            }
                            System.out.println(parentName);
                            String finalParentName = String.valueOf(parentName);
                            Class<? extends Enum<?>> relevantClass =
                                    enumFieldsMap.get(fieldName).stream()
                                            .filter(item ->
                                                    item.containsKey(finalParentName))
                                            .map(item -> item
                                                    .get(finalParentName))
                                            .findFirst()
                                            .orElse(null);

                            validateEnumFields(fieldName, fieldValue, relevantClass, errors);
                        }
                        else {
                            // list size is one, get first item from list, then get first key value of map.
                            Class<? extends Enum<?>> currentClass =
                                    enumFieldsMap.get(fieldName).get(0).get("");
                            validateEnumFields(fieldName, fieldValue, currentClass, errors);
                        }
                    }
                    if (numberFieldsMap.containsKey(fieldName)) {
                        validateNumberFields(fieldName, fieldValue, numberFieldsMap.get(fieldName), errors);
                    }
                }
            }
        }
        return new BookingValidationException(responseString, errors, null, null);
    }

    private void validateEnumFields(String fieldName, String fieldValue, Class<? extends Enum<?>> clazz, List<ValidationError> errors) {
        if (clazz != null) {
            List<String> validEnumValues =
                    Arrays.stream(clazz.getEnumConstants())
                            .map(Enum::name)
                            .collect(Collectors.toList());

            if (!validEnumValues.contains(fieldValue)) {
                errors.add(ValidationError.builder(messages, ERROR_333333)
                        .invalidFieldName(fieldName)
                        .invalidFieldValue(fieldValue)
                        .build());
            }
        }
    }

     private void validateNumberFields(String fieldName, String fieldValue, Class clazz, List<ValidationError> errors) {
         boolean isError = false;

         if (clazz == Integer.class) {
             isError = !isInt(fieldValue);
         }
         if (clazz == Double.class) {
             isError = !isDouble(fieldValue);
         }
         if (clazz == Long.class) {
             isError = !isLong(fieldValue);
         }

         if (isError) {
             errors.add(ValidationError.builder(messages, ERROR_444444)
                     .invalidFieldName(fieldName)
                     .invalidFieldValue(fieldValue)
                     .build());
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
    private static boolean isLong(String s) {
        try {
            long i = Long.parseLong(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    private static boolean isDouble(String s) {
        try {
            double i = Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
