package com.inttra.mercury.webbl.validation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.webbl.exceptions.CodedException;
import com.inttra.mercury.webbl.util.MessageSupport;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.metadata.ConstraintDescriptor;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.internal.engine.ConstraintViolationImpl;
import org.hibernate.validator.internal.engine.path.PathImpl;

import java.util.List;
import java.util.stream.Collectors;

@ToString
@Builder(builderMethodName = "privateBuilder")
public class ValidationError implements CodedException {

    private static final MessageSupport friendlyNames = new MessageSupport("friendlynames");

    @NonNull
    @JsonIgnore
    private MessageSupport messages;

    @NonNull
    @JsonIgnore
    @Getter
    private String key;

    @NonNull
    @Getter
    private String code;

    @Getter
    private String message;

    @JsonIgnore
    private String friendlyName;

    @JsonIgnore
    private ValidationRule rule;

    @JsonIgnore
    @Getter
    private ConstraintViolation<?> constraintViolation;

    @JsonIgnore
    @Getter
    @Setter
    @Builder.Default
    private String validationType = ValidationType.ERROR.getValidationType();

    public static ValidationErrorBuilder builder(MessageSupport messages, ConstraintViolation<?> cv) {
        // message code is specified on the annotation via the "message" property or defaulted
        // message key is defaulted to the name of the annotation class
        ConstraintDescriptor<?> desc = cv.getConstraintDescriptor();
        String key = desc.getAnnotation().annotationType().getName();
        String code = calcCodeForKey(desc.getMessageTemplate());
        return privateBuilder().messages(messages).key(key).code(code).constraintViolation(cv);
    }

    private static String calcCodeForKey(String key) {
        switch (key) {
            // default keys for standard annotations
            case "{javax.validation.constraints.Size.message}":
            case "{javax.validation.constraints.Min.message}":
            case "com.inttra.mercury.booking.util.StringListPattern":
            case "com.inttra.mercury.booking.util.DoubleLengthValidator":
                return "999990";
            case "{javax.validation.constraints.Max.message}":
                return "777770";
            default:
                return key;
        }
    }

    public static ValidationErrorBuilder builder(MessageSupport messages, String code) {
        // message key is the same as code
        return privateBuilder().messages(messages).key(code).code(code);
    }

    public static ValidationErrorBuilder builder() {
        return privateBuilder();
    }

    public static MultivaluedHashMap<String, ValidationMessage> validationErrorsToResponse(List<ValidationError> validationErrors) {
        MultivaluedHashMap<String, ValidationMessage> errors = new MultivaluedHashMap<>();
        for (ValidationError error : validationErrors) {
            ValidationMessage vaidationMessage = ValidationMessage.builder().
                    message(error.getMessage()).
                    messageType(error.getValidationType()).
                    messageCode(error.getCode()).
                    build();
            errors.add(error.getCode(), vaidationMessage);
        }
        return errors;
    }

    public static MultivaluedHashMap<String, String> extractErrorsOrWarnings(MultivaluedHashMap<String, ValidationMessage> errorsAndWarning, ValidationType validationType) {
        MultivaluedHashMap<String, String> outMap = new MultivaluedHashMap();
        if (errorsAndWarning != null && !errorsAndWarning.isEmpty()) {
            errorsAndWarning.forEach((x, y) -> {
                List<ValidationMessage> validationMessages;
                // Older OV's may have a null type defined in which case they are treated as errors
                if (validationType == ValidationType.ERROR) {
                    validationMessages = y.stream().filter(m -> m != null && (m.getMessageType() == null || m.getMessageType().equalsIgnoreCase(validationType.getValidationType()))).collect(Collectors.toList());
                } else {
                    validationMessages = y.stream().filter(m -> m != null && (m.getMessageType() != null && m.getMessageType().equalsIgnoreCase(validationType.getValidationType()))).collect(Collectors.toList());
                }
                if (!validationMessages.isEmpty()) {
                    List<String> msg = validationMessages.stream().map(i -> i.getMessage()).collect(Collectors.toList());
                    outMap.put(x, msg);
                }
            });
        }
        return outMap;
    }

    String calcFriendlyName(ValidationContext context) {
        if (constraintViolation != null) {
            String propertyName = ((PathImpl) constraintViolation.getPropertyPath()).getLeafNode().getName();
            return friendlyNames.getString(propertyName, context.getLocale(), propertyName);
        } else {
            return null;
        }
    }

    String calcFieldName() {
        if (constraintViolation != null) {
            return ((PathImpl) constraintViolation.getPropertyPath()).getLeafNode().getName();
        } else {
            return null;
        }
    }

    String calcExpectedValues() {
        if (constraintViolation != null) {
            Object value = ((ConstraintViolationImpl) constraintViolation).getExpressionVariables().get("expectedValues");
            if (value != null) {
                return value.toString();
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    String calcListInvalidValue() {
        if (constraintViolation != null) {
            Object value = ((ConstraintViolationImpl) constraintViolation).getExpressionVariables().get("invalidValue");
            if (value != null) {
                return MessageSupport.FunctionMapperImpl.trunc(value.toString());
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public String calcDefaultMessage() {
        return messages.resolveMessage(
                key,
                MessageSupport.newELContext(
                        "constraintViolation",
                        constraintViolation,
                        "code",
                        code,
                        "rule",
                        rule,
                        "validationType",
                        validationType
                ));
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
