package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.util.MessageSupport;

public class ValidationSupport {

  private static final ValidatorFactory jsr303ValidatorFactory =
      Validation.buildDefaultValidatorFactory();

  private static final MessageSupport messages = new MessageSupport("ValidationSupport");

  public static final boolean notNullNotEmpty(String s) {
    return s != null && !"".equals(s.trim());
  }

  public static final List<ValidationError> mustBeJsr303Valid(
		  BookingRequestContract input, ValidationContext context) {
    Validator validator = jsr303ValidatorFactory.getValidator();
    Set<ConstraintViolation<BookingRequestContract>> cvs = validator.validate(input);
    List<ValidationError> errors = new ArrayList<ValidationError>();
    for (ConstraintViolation<BookingRequestContract> cv : cvs) {
      String key = cv.getMessageTemplate().replaceAll("(\\{)|(\\})", "");
      String message =
          messages.resolveMessage(
              key,
              MessageSupport.newELContext(
                  "input",
                  input,
                  "context",
                  context,
                  "path",
                  cv.getPropertyPath(),
                  "value",
                  cv.getInvalidValue()));
      errors.add(new ValidationError(key, message));
    }
    return errors;
  }
}
