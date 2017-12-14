package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;

@Singleton
public class ValidationPlanFactory {

  private CarrierValidations carrierValidations;

  private SubmitterValidations submitterValidations;

  @Inject
  public ValidationPlanFactory(
      CarrierValidations carrierValidations, SubmitterValidations submitterValidations) {
    this.carrierValidations = carrierValidations;
    this.submitterValidations = submitterValidations;
  }

  public ValidationPlan newValidationPlan(BookingRequestContract input, ValidationContext context) {

    List<ValidationRule> rules = new ArrayList<ValidationRule>();

    rules.add(ValidationSupport::mustBeJsr303Valid);

    if (input.getBookingState() == BookingRequestStateType.BookingRequest) {
      rules.add(carrierValidations::bookingMustNotExist);
      rules.add(submitterValidations::carrierReferenceNumberMustBeUnique);
    } else if (input.getAction() == BookingAction.AMEND
        || input.getAction() == BookingAction.CANCEL) {
      rules.add(carrierValidations::bookingMustExist);
      rules.add(submitterValidations::carrierReferenceNumberMustMatch);
    }

    return new ValidationPlan(rules);
  }
}
