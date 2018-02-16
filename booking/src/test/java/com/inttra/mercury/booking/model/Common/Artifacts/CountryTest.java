package com.inttra.mercury.booking.model.Common.Artifacts;

import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;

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

        country.setCountryCodeValue(TestSupport.genRandomString("", 71));
        Set<ConstraintViolation<Country>> constraintViolations = validator.validate(country);
        for (ConstraintViolation<Country> constraintViolation : constraintViolations) {
            String key = constraintViolation.getMessageTemplate().replaceAll("(\\{)|(\\})", "");
            ValidationError error = ValidationError.builder(messages, key).constraintViolation(constraintViolation).build();
            error.calcMessage(null, null);
            Assert.assertTrue(error.getMessage().contains("country"));
            Assert.assertTrue(error.getMessage().contains("must be between"));
        }
    }
}
