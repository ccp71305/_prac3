package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.validation.ValidationContext;
import org.mockito.Mockito;
import org.testng.annotations.BeforeTest;

public class PartyValidationsTest {

    private PartyValidations validations;
    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;

    @BeforeTest
    public void setUp() throws Exception {
        validations = new PartyValidations();
        confirmPendingMessage = new ConfirmPendingMessage();
        validationContext = Mockito.mock(ValidationContext.class);
        Mockito.when(validationContext.getLocale()).thenCallRealMethod();
    }
}
