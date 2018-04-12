package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;

public class PlanFactoryProvider {

    public  static PlanFactory getValidationPlanFactory(BookingState bookingState){
        switch (bookingState){
            case CONFIRM:
            case PENDING:
                return new com.inttra.mercury.booking.inbound.confirmation.validation.ValidationPlanFactory();

                default:
                throw new IllegalArgumentException("Invalid State type for Validation plan factory");

        }
    }
}
