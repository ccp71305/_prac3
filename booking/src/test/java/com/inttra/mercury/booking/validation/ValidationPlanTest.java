package com.inttra.mercury.booking.validation;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.util.CollectionSupport;
import java.util.Collections;
import java.util.List;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ValidationPlanTest {

    @Test
    public void testUnhandledException() {

        ValidationRule rule0 =
            (i, vc) -> CollectionSupport.list(new ValidationError("key0", "message0"));

        ValidationRule rule1 =
            (i, vc) -> {
                throw new RuntimeException("message1");
            };

        ValidationRule rule2 =
            (i, vc) -> CollectionSupport.list(new ValidationError("key2", "message2"));

        ValidationPlan plan = new ValidationPlan(CollectionSupport.list(rule0, rule1, rule2));

        BookingService bookingService = Mockito.mock(BookingService.class);

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

        Contract input = Mockito.mock(BookingRequestContract.class);

        Booking booking = Mockito.mock(Booking.class);

        ValidationContext vc =
            new ValidationContext(actor, booking, Collections.emptySet(),Collections.emptySet());

        plan.execute(input, vc);
        List<ValidationError> errors = vc.getValidationErrors();

                Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 3);
        Assert.assertEquals(errors.get(0).getKey(), "key0");
        Assert.assertEquals(errors.get(0).getMessage(), "message0");
        Assert.assertEquals(errors.get(1).getKey(), ValidationPlan.UNHANDLED_EXCEPTION_KEY);
        Assert.assertEquals(
            errors.get(1).getMessage(),
            String.format(
                "An unhandled exception occurred during the application of validation rule %s: %s",
                rule1, "message1"));
        Assert.assertEquals(errors.get(2).getKey(), "key2");
        Assert.assertEquals(errors.get(2).getMessage(), "message2");
    }

    @Test
    public void testSuccess() {

        ValidationRule rule0 = (i, vc) -> Collections.emptyList();

        ValidationRule rule1 = (i, vc) -> Collections.emptyList();

        ValidationRule rule2 = (i, vc) -> Collections.emptyList();

        ValidationPlan plan = new ValidationPlan(CollectionSupport.list(rule0, rule1, rule2));

        BookingService bookingService = Mockito.mock(BookingService.class);

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

        Contract input = Mockito.mock(BookingRequestContract.class);

        Booking booking = Mockito.mock(Booking.class);

        ValidationContext vc =
            new ValidationContext(actor, booking, Collections.emptySet(),Collections.emptySet());

        plan.execute(input, vc);
        List<ValidationError> errors = vc.getValidationErrors();

        Assert.assertNotNull(errors);
        Assert.assertTrue(errors.isEmpty());
    }
}
