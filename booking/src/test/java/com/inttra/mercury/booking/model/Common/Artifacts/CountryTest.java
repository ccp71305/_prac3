package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.testng.Assert.*;

public class CountryTest {

    private Validator validator;
    private MessageSupport messages;

    @BeforeMethod
    public void setUp() throws Exception {
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
        messages = new MessageSupport("ValidationSupport");
    }

    @Test
    public void testCountrySize() throws Exception {
        Country country = new Country();

        country.setCountry(TestSupport.genRandomString("", 71));
        Set<ConstraintViolation<Country>> constraintViolations = validator.validate(country);
        List<ValidationError> errors = new ArrayList<ValidationError>();
        for (ConstraintViolation<Country> constraintViolation : constraintViolations) {
            String key = constraintViolation.getMessageTemplate().replaceAll("(\\{)|(\\})", "");
            String message =
                    messages.resolveMessage(
                            key,
                            MessageSupport.newELContext(
                                    "input",
                                    country,
                                    "path",
                                    constraintViolation.getPropertyPath(),
                                    "value",
                                    constraintViolation.getInvalidValue(),
                                    "constraintDescriptor",
                                    constraintViolation.getConstraintDescriptor()));
            errors.add(new ValidationError(key, message));
            Assert.assertEquals(1, errors.size());
            Assert.assertTrue(errors.iterator().next().getMessage().contains("country"));
            Assert.assertTrue(errors.iterator().next().getMessage().contains("must be between"));
            System.out.println(errors.iterator().next().getMessage().toString());
        }
    }
}
