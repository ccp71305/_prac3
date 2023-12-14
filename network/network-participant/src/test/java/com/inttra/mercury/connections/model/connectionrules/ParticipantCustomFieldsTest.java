package com.inttra.mercury.connections.model.connectionrules;

import com.inttra.mercury.validator.BeanValidator;
import org.junit.Test;

import jakarta.validation.ConstraintViolationException;

public class ParticipantCustomFieldsTest {

    @Test(expected = ConstraintViolationException.class)
    public void ParticipantCustomFieldsValidation() {
        // Null object
        ParticipantCustomFields pCustomFields = ParticipantCustomFields.builder().build();
        BeanValidator.validateAndThrow(pCustomFields);
    }

    @Test(expected = ConstraintViolationException.class)
    public void ParticipantCustomFieldValidationEx1() {
        // Invalid Network ParticipantId
        ParticipantCustomFields pCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(0)
                .build();
        BeanValidator.validateAndThrow(pCustomFields);
    }

    @Test(expected = ConstraintViolationException.class)
    public void ParticipantCustomFieldValidationEx2() {
        // Empty Displayname
        ParticipantCustomFields pCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(10)
                .customFields(CustomFields.builder()
                        .field01(CustomField.builder().build())
                        .build())
                .build();
        BeanValidator.validateAndThrow(pCustomFields);
    }

    @Test(expected = ConstraintViolationException.class)
    public void ParticipantCustomFieldValidationEx3() {
        // Blank displayName
        ParticipantCustomFields pCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(10)
                .customFields(CustomFields.builder()
                        .field01(CustomField.builder()
                                .displayName("    ")
                                .build())
                        .build())
                .build();
        BeanValidator.validateAndThrow(pCustomFields);
    }

    @Test(expected = ConstraintViolationException.class)
    public void ParticipantCustomFieldValidationEx4() {
        // Duplicate DisplayName
        ParticipantCustomFields pCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(10)
                .customFields(CustomFields.builder()
                        .field01(CustomField.builder()
                                .displayName("Test")
                                .build())
                        .field02(CustomField.builder()
                                .displayName("Test")
                                .build())
                        .build())
                .build();
        BeanValidator.validateAndThrow(pCustomFields);
    }
}