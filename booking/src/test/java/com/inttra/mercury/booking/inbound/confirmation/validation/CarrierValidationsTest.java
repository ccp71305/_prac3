package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.List;
import org.apache.logging.log4j.util.Strings;
import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CarrierValidationsTest {

    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;
    private CarrierValidations carrierValidations;

    @BeforeMethod
    public void setUp() throws Exception {
        confirmPendingMessage = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        validationContext = Mockito.mock(ValidationContext.class);
        carrierValidations = new CarrierValidations();
    }

    @Test
    public void testCarrierBookingNumberMustExistForSuccess() throws Exception {
        confirmPendingMessage.setCarrierReferenceNumber(
            TestSupport.genRandomString("CARRIER_REF_NUM_"));
        List<ValidationError> validationErrors = carrierValidations.carrierBookingNumberMustExist(
            confirmPendingMessage, validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(0, validationErrors.size());
    }

    @Test
    public void testCarrierBookingNumberMustExistForError() throws Exception {
        confirmPendingMessage.setCarrierReferenceNumber(Strings.EMPTY);
        List<ValidationError> validationErrors = carrierValidations.carrierBookingNumberMustExist(
            confirmPendingMessage, validationContext);

        String errorCode = CarrierValidations.getERROR_206821();
        Assert.assertNotNull(errorCode);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(1, validationErrors.size());
        Assert.assertNotNull(validationErrors.get(0).getCode());
        Assert.assertEquals(errorCode, validationErrors.get(0).getCode());
    }
}
