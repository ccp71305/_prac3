package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;

@Singleton
public class ValidationPlanFactory {

  private CarrierValidations carrierValidations;

  private BookerValidations bookerValidations;

  @Inject
  public ValidationPlanFactory(
      CarrierValidations carrierValidations, BookerValidations bookerValidations) {
    this.carrierValidations = carrierValidations;
    this.bookerValidations = bookerValidations;
  }

  public ValidationPlan newValidationPlan(Contract contract, ValidationContext context) {

    List<ValidationRule> rules = new ArrayList<ValidationRule>();

    rules.add(ValidationSupport::mustBeJsr303Valid);

    if (contract.getBookingStateValue() == BookingState.REQUEST) {
      rules.add(carrierValidations::bookingMustNotExist);
      rules.add(bookerValidations::carrierReferenceNumberMustBeUnique);
    } else if (contract.getBookingStateValue() == BookingState.AMEND
        || contract.getBookingStateValue() == BookingState.CANCEL) {
      rules.add(carrierValidations::bookingMustExist);
      rules.add(bookerValidations::carrierReferenceNumberMustMatch);
    }

    return new ValidationPlan(rules);
  }
}
