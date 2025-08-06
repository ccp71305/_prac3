package com.inttra.mercury.booking.inbound.decline.validation;

import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

public class HeaderValidationsTest {

    private HeaderValidations headerValidations;
    private ValidationHelper validationHelper;
    private ValidationContext validationContext;
    private DeclineReplaceMessage declineReplaceMessage;

    @BeforeEach
    void setUp() {
        validationHelper = mock(ValidationHelper.class);
        headerValidations = new HeaderValidations(validationHelper);
        validationContext = new ValidationContext();
        declineReplaceMessage = new DeclineReplaceMessage();
    }

    @Test
    void checkCOMForCTA_returnsErrorWhenNameExistsWithoutContactInformation() {
        Contact contact = new Contact();
        contact.setName("John Doe");
        declineReplaceMessage.setTransactionContact(contact);

        List<ValidationError> errors = headerValidations.checkCOMForCTA(declineReplaceMessage, validationContext);

        assertNotNull(errors);
        assertEquals(1, errors.size());
        assertEquals(HeaderValidations.ERROR_228007, errors.get(0).getKey());
    }

    @Test
    void checkCOMForCTA_returnsNoErrorWhenNameAndContactInformationExist() {
        Contact contact = new Contact();
        contact.setName("John Doe");
        contact.setEmails(Collections.singletonList("john.doe@example.com"));
        declineReplaceMessage.setTransactionContact(contact);

        List<ValidationError> errors = headerValidations.checkCOMForCTA(declineReplaceMessage, validationContext);

        assertTrue(errors.isEmpty());
    }

    @Test
    void checkCOMForCTA_returnsNoErrorWhenContactIsNull() {
        declineReplaceMessage.setTransactionContact(null);

        List<ValidationError> errors = headerValidations.checkCOMForCTA(declineReplaceMessage, validationContext);

        assertTrue(errors.isEmpty());
    }

    @Test
    void checkCOMForCTA_returnsNoErrorWhenNameIsNull() {
        Contact contact = new Contact();
        contact.setEmails(Collections.singletonList("john.doe@example.com"));
        declineReplaceMessage.setTransactionContact(contact);

        List<ValidationError> errors = headerValidations.checkCOMForCTA(declineReplaceMessage, validationContext);

        assertTrue(errors.isEmpty());
    }
    
}
