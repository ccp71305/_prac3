package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;

import java.io.Serializable;
import java.util.List;

@FunctionalInterface
public interface ValidationRule extends Serializable {

  List<ValidationError> apply(BookingRequestContract input, ValidationContext validationContext) throws Exception;
}
