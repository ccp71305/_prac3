package com.inttra.mercury.booking.inbound.decline.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.Arrays;
import java.util.List;
import org.junit.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class EssentialValidationsTest {

    private ValidationContext context;
    private DeclineMessage declineMessage;
    private EssentialValidations essentialValidations;

    @BeforeMethod
    public void setUp() {
        context = new ValidationContext();
        declineMessage = new DeclineMessage();
        declineMessage.setBookingState(BookingState.DECLINE);
        essentialValidations = new EssentialValidations();
    }

    @Test
    public void testCarrierCommentsExists() {
        declineMessage.setCarrierComments(Arrays.asList(TestSupport.genRandomString("COMMENT1_"),
            TestSupport.genRandomString("COMMENT2_")));
        List<ValidationError> errorList = essentialValidations.carrierCommentsMustExist(declineMessage, context);
        Assert.assertNotNull(errorList);
        Assert.assertTrue(errorList.isEmpty());
    }

    @Test
    public void testCarrierCommentsDoesNotExists() {
        List<ValidationError> errorList = essentialValidations.carrierCommentsMustExist(declineMessage, context);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(1, errorList.size());
        Assert.assertEquals(EssentialValidations.ERROR_206800,errorList.get(0).getKey());
    }
}
