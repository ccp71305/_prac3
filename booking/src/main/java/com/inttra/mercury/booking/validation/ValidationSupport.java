package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

public class ValidationSupport {

    private static final ValidatorFactory jsr303ValidatorFactory =
        Validation.buildDefaultValidatorFactory();

    private static final MessageSupport messages = new MessageSupport("ValidationSupport");

    public static final boolean notNullNotEmpty(String s) {
        return s != null && !"".equals(s.trim());
    }

    public static final List<ValidationError> mustBeJsr303Valid(
        @Valid Contract contract, ValidationContext context) {
        Validator validator = jsr303ValidatorFactory.getValidator();
        Set<ConstraintViolation<Contract>> cvs = validator.validate(contract);
        List<ValidationError> errors = new ArrayList<ValidationError>();
        for (ConstraintViolation<Contract> cv : cvs) {
            String key = cv.getMessageTemplate().replaceAll("(\\{)|(\\})", "");
            String message =
                messages.resolveMessage(
                    key,
                    MessageSupport.newELContext(
                        "input",
                        contract,
                        "context",
                        context,
                        "path",
                        cv.getPropertyPath(),
                        "value",
                        cv.getInvalidValue(),
                        "constraintDescriptor",
                        cv.getConstraintDescriptor()));
            errors.add(new ValidationError(key, message));
        }
        return errors;
    }
}
