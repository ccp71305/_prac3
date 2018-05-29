package com.inttra.mercury.booking.inbound.confirmation.validation;


import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.service.BookingValidationException;
import org.junit.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

public class RawFieldValidationsTest {
    private RawFieldValidations rawFieldValidations;

    @BeforeMethod
    public void setUp() throws IOException{
        ConfirmPendingMessage confirmPendingMessage = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        rawFieldValidations = RawFieldValidations.builder()
                .responseString(confirmPendingMessage.toString())
                .clazz(ConfirmPendingMessage.class)
                .build();
    }

    @Test
    public void testName() throws BookingValidationException , IOException{
        BookingValidationException bookingValidationException = rawFieldValidations.validator();
        Assert.assertNotNull(bookingValidationException.getErrors());
        throw bookingValidationException;
    }
}