package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;

import java.io.Serializable;
import java.util.List;

@FunctionalInterface
public interface ValidationRule extends Serializable {

  List<ValidationError> apply(Contract contract, ValidationContext validationContext) throws Exception;
}
