package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlan;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class ValidationPlanFactoryTest {

  @Test
  public void testNewValidationPlan() throws Exception {
      ConfirmPendingMessage confirmPendingContract = Mockito.mock(ConfirmPendingMessage.class);
      Mockito.when(confirmPendingContract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

      ValidationContext context = Mockito.mock(ValidationContext.class);

      ValidationPlanFactory validationPlanFactory = new ValidationPlanFactory();
      ValidationPlan validationPlan = validationPlanFactory.newValidationPlan(confirmPendingContract, context);

      Assert.assertNotNull(validationPlan);
  }
}