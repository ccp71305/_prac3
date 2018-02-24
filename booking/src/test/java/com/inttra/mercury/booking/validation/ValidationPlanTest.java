package com.inttra.mercury.booking.validation;

import java.util.Collections;
import java.util.List;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.util.CollectionSupport;

public class ValidationPlanTest {

    @Test
    public void testUnhandledException() {
    	
    	MessageSupport messageSupport = Mockito.mock(MessageSupport.class);
    	Mockito.when(messageSupport.resolveMessage(Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(new Answer<String>() {
			@Override
			public String answer(InvocationOnMock invocation) throws Throwable {
				return invocation.getArgument(0) + "_message";
			}
    	});

        ValidationRule rule0 =
            (i, vc) -> CollectionSupport.list(ValidationError.builder(messageSupport, "code0").build());

        ValidationRule rule1 =
            (i, vc) -> {
                throw new RuntimeException("message1");
            };

        ValidationRule rule2 =
            (i, vc) -> CollectionSupport.list(ValidationError.builder(messageSupport, "code2").build());

        ValidationPlan plan = new ValidationPlan(CollectionSupport.list(rule0, rule1, rule2));

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

        Contract input = Mockito.mock(BookingRequestContract.class);

        Booking booking = Mockito.mock(Booking.class);

        ValidationContext vc =
            new ValidationContext(actor, booking, Collections.emptySet(),Collections.emptySet(), Channel.WEB);

        plan.execute(input, vc);
        List<ValidationError> errors = vc.getValidationErrors();

                Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 3);
        Assert.assertEquals(errors.get(0).getCode(), "code0");
        Assert.assertEquals(errors.get(0).getMessage(), "code0_message");

        Assert.assertEquals(errors.get(1).getCode(), ValidationPlan.UNHANDLED_EXCEPTION_KEY);
        Assert.assertEquals(
            errors.get(1).getMessage(),
            String.format(
                "An unhandled exception occurred during the application of validation rule %s: %s",
                rule1, "message1"));

        Assert.assertEquals(errors.get(2).getCode(), "code2");
        Assert.assertEquals(errors.get(2).getMessage(), "code2_message");
    }

    @Test
    public void testSuccess() {

        ValidationRule rule0 = (i, vc) -> Collections.emptyList();

        ValidationRule rule1 = (i, vc) -> Collections.emptyList();

        ValidationRule rule2 = (i, vc) -> Collections.emptyList();

        ValidationPlan plan = new ValidationPlan(CollectionSupport.list(rule0, rule1, rule2));

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

        Contract input = Mockito.mock(BookingRequestContract.class);

        Booking booking = Mockito.mock(Booking.class);

        ValidationContext vc =
            new ValidationContext(actor, booking, Collections.emptySet(),Collections.emptySet(), Channel.WEB);

        plan.execute(input, vc);
        List<ValidationError> errors = vc.getValidationErrors();

        Assert.assertNotNull(errors);
        Assert.assertTrue(errors.isEmpty());
    }
}
